package com.devsu.banking.account.service;


import com.devsu.banking.account.dto.ReporteDto;
import com.devsu.banking.account.entity.Cuenta;
import com.devsu.banking.account.entity.Movimiento;
import com.devsu.banking.account.exception.ClienteNotFoundException;
import com.devsu.banking.account.exception.CuentaNotFoundException;
import com.devsu.banking.account.repository.CuentaRepository;
import com.devsu.banking.account.repository.MovimientoRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReporteService {

    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;
    private final WebClient.Builder webClientBuilder;

    @Value("${microservices.client-service.url}")
    private String clientServiceUrl;

    public ReporteService(CuentaRepository cuentaRepository,
                          MovimientoRepository movimientoRepository,
                          WebClient.Builder webClientBuilder) {
        this.cuentaRepository = cuentaRepository;
        this.movimientoRepository = movimientoRepository;
        this.webClientBuilder = webClientBuilder;
    }


    public ReporteDto generarReporteEstadoCuenta(String clienteId,
                                                 LocalDateTime fechaInicio,
                                                 LocalDateTime fechaFin) {

        if (fechaInicio.isAfter(fechaFin)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin");
        }

        String nombreCliente = obtenerNombreCliente(clienteId);

        List<Cuenta> cuentas = cuentaRepository.findByClienteId(clienteId);
        if (cuentas.isEmpty()) {
            throw CuentaNotFoundException.porCliente(clienteId);
        }

        List<ReporteDto.CuentaReporteDto> cuentasReporte = new ArrayList<>();

        for (Cuenta cuenta : cuentas) {
            ReporteDto.CuentaReporteDto cuentaReporte = new ReporteDto.CuentaReporteDto(
                    cuenta.getNumeroCuenta(),
                    cuenta.getTipoCuenta(),
                    cuenta.getSaldoInicial(),
                    cuenta.getSaldoActual(),
                    cuenta.getEstado(),
                    new ArrayList<>()
            );

            List<Movimiento> movimientos = movimientoRepository.findMovimientosParaReporte(
                    cuenta.getNumeroCuenta(), fechaInicio, fechaFin);

            List<ReporteDto.MovimientoReporteDto> movimientosReporte = movimientos.stream()
                    .map(this::convertirMovimientoAReporteDto)
                    .collect(Collectors.toList());

            cuentaReporte.setMovimientos(movimientosReporte);
            cuentasReporte.add(cuentaReporte);
        }

        ReporteDto reporte = new ReporteDto(clienteId, nombreCliente, fechaInicio, fechaFin, cuentasReporte);
        return reporte;
    }

    public ReporteDto generarReportePorCuenta(String numeroCuenta,
                                              LocalDateTime fechaInicio,
                                              LocalDateTime fechaFin) {

        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> CuentaNotFoundException.porNumeroCuenta(numeroCuenta));

        String nombreCliente = obtenerNombreCliente(cuenta.getClienteId());

        ReporteDto.CuentaReporteDto cuentaReporte = new ReporteDto.CuentaReporteDto(
                cuenta.getNumeroCuenta(),
                cuenta.getTipoCuenta(),
                cuenta.getSaldoInicial(),
                cuenta.getSaldoActual(),
                cuenta.getEstado(),
                new ArrayList<>()
        );

        List<Movimiento> movimientos = movimientoRepository.findMovimientosParaReporte(
                numeroCuenta, fechaInicio, fechaFin);

        List<ReporteDto.MovimientoReporteDto> movimientosReporte = movimientos.stream()
                .map(this::convertirMovimientoAReporteDto)
                .collect(Collectors.toList());

        cuentaReporte.setMovimientos(movimientosReporte);

        List<ReporteDto.CuentaReporteDto> cuentas = new ArrayList<>();
        cuentas.add(cuentaReporte);

        ReporteDto reporte = new ReporteDto(cuenta.getClienteId(), nombreCliente, fechaInicio, fechaFin, cuentas);
        return reporte;
    }

    public ReporteEstadisticasDto obtenerEstadisticasCuenta(String numeroCuenta,
                                                            LocalDateTime fechaInicio,
                                                            LocalDateTime fechaFin) {

        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> CuentaNotFoundException.porNumeroCuenta(numeroCuenta));

        List<Movimiento> movimientos = movimientoRepository.findMovimientosParaReporte(
                numeroCuenta, fechaInicio, fechaFin);

        return calcularEstadisticas(cuenta, movimientos);
    }


    /**
     * Generar reporte de movimientos recientes por cliente
     */
    public ReporteDto generarReporteMovimientosRecientes(String clienteId, int ultimosDias) {
        LocalDateTime fechaFin = LocalDateTime.now();
        LocalDateTime fechaInicio = fechaFin.minusDays(ultimosDias);

        return generarReporteEstadoCuenta(clienteId, fechaInicio, fechaFin);
    }

    @CircuitBreaker(name = "clientService", fallbackMethod = "obtenerNombreClienteFallback")
    @Retry(name = "clientService")
    private String obtenerNombreCliente(String clienteId) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication != null ? authentication.getName() : "system";
            
            String roles = authentication != null && authentication.getAuthorities() != null 
                ? authentication.getAuthorities().stream()
                    .map(auth -> auth.getAuthority())
                    .reduce((a, b) -> a + "," + b)
                    .orElse("ROLE_ADMIN")
                : "ROLE_ADMIN";

            WebClient webClient = webClientBuilder.build();

            ClienteResponse cliente = webClient.get()
                    .uri(clientServiceUrl + "/api/clientes/clienteId/" + clienteId)
                    .header("X-User-Username", username)
                    .header("X-User-Roles", roles)
                    .retrieve()
                    .bodyToMono(ClienteResponse.class)
                    .block();

            return cliente != null ? cliente.getNombre() : "Cliente " + clienteId;

        } catch (Exception e) {
            throw ClienteNotFoundException.porClienteId(clienteId);
        }
    }

    private String obtenerNombreClienteFallback(String clienteId, Exception e) {
        return "Cliente " + clienteId + " (Servicio no disponible)";
    }

    private ReporteDto.MovimientoReporteDto convertirMovimientoAReporteDto(Movimiento movimiento) {
        return new ReporteDto.MovimientoReporteDto(
                movimiento.getFecha(),
                movimiento.getTipoMovimiento(),
                movimiento.getValor(),
                movimiento.getSaldo(),
                movimiento.getDescripcion()
        );
    }

    public static class ClienteResponse {
        private Long personaId;
        private String nombre;
        private String genero;
        private Integer edad;
        private String identificacion;
        private String direccion;
        private String telefono;
        private String clienteId;
        private String contrasena;
        private Boolean estado;

        public Long getPersonaId() { return personaId; }
        public void setPersonaId(Long personaId) { this.personaId = personaId; }
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public String getGenero() { return genero; }
        public void setGenero(String genero) { this.genero = genero; }
        public Integer getEdad() { return edad; }
        public void setEdad(Integer edad) { this.edad = edad; }
        public String getIdentificacion() { return identificacion; }
        public void setIdentificacion(String identificacion) { this.identificacion = identificacion; }
        public String getDireccion() { return direccion; }
        public void setDireccion(String direccion) { this.direccion = direccion; }
        public String getTelefono() { return telefono; }
        public void setTelefono(String telefono) { this.telefono = telefono; }
        public String getClienteId() { return clienteId; }
        public void setClienteId(String clienteId) { this.clienteId = clienteId; }
        public String getContrasena() { return contrasena; }
        public void setContrasena(String contrasena) { this.contrasena = contrasena; }
        public Boolean getEstado() { return estado; }
        public void setEstado(Boolean estado) { this.estado = estado; }
    }

    public static class ReporteEstadisticasDto {
        private String numeroCuenta;
        private java.math.BigDecimal saldoActual;
        private int totalMovimientos;
        private long totalDepositos;
        private long totalRetiros;

        public String getNumeroCuenta() { return numeroCuenta; }
        public void setNumeroCuenta(String numeroCuenta) { this.numeroCuenta = numeroCuenta; }

        public java.math.BigDecimal getSaldoActual() { return saldoActual; }
        public void setSaldoActual(java.math.BigDecimal saldoActual) { this.saldoActual = saldoActual; }

        public int getTotalMovimientos() { return totalMovimientos; }
        public void setTotalMovimientos(int totalMovimientos) { this.totalMovimientos = totalMovimientos; }

        public long getTotalDepositos() { return totalDepositos; }
        public void setTotalDepositos(long totalDepositos) { this.totalDepositos = totalDepositos; }

        public long getTotalRetiros() { return totalRetiros; }
        public void setTotalRetiros(long totalRetiros) { this.totalRetiros = totalRetiros; }
    }

    /**
     * Calcular estadísticas de una cuenta
     */
    private ReporteEstadisticasDto calcularEstadisticas(Cuenta cuenta, List<Movimiento> movimientos) {
        ReporteEstadisticasDto estadisticas = new ReporteEstadisticasDto();
        estadisticas.setNumeroCuenta(cuenta.getNumeroCuenta());
        estadisticas.setSaldoActual(cuenta.getSaldoActual());
        estadisticas.setTotalMovimientos(movimientos.size());

        long depositos = movimientos.stream()
                .filter(m -> "DEPOSITO".equals(m.getTipoMovimiento()))
                .count();

        long retiros = movimientos.stream()
                .filter(m -> "RETIRO".equals(m.getTipoMovimiento()))
                .count();

        estadisticas.setTotalDepositos(depositos);
        estadisticas.setTotalRetiros(retiros);

        return estadisticas;
    }
}
