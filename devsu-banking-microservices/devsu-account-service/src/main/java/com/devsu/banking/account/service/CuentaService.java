package com.devsu.banking.account.service;


import com.devsu.banking.account.dto.CuentaDto;
import com.devsu.banking.account.entity.Cuenta;
import com.devsu.banking.account.exception.ClienteNotFoundException;
import com.devsu.banking.account.exception.CuentaAlreadyExistsException;
import com.devsu.banking.account.exception.CuentaNotFoundException;
import com.devsu.banking.account.repository.CuentaRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de gestión de cuentas bancarias.
 */
@Service
@Transactional
public class CuentaService implements ICuentaService {

    private final CuentaRepository cuentaRepository;
    private final WebClient.Builder webClientBuilder;
    private final NotificacionService notificacionService;

    @Value("${microservices.client-service.url}")
    private String clientServiceUrl;

    public CuentaService(CuentaRepository cuentaRepository, 
                        WebClient.Builder webClientBuilder,
                        NotificacionService notificacionService) {
        this.cuentaRepository = cuentaRepository;
        this.webClientBuilder = webClientBuilder;
        this.notificacionService = notificacionService;
    }

    @Override
    @CacheEvict(value = "cuentasByCliente", key = "#cuentaDto.clienteId")
    public CuentaDto crearCuenta(CuentaDto cuentaDto) {
        if (cuentaRepository.existsByNumeroCuenta(cuentaDto.getNumeroCuenta())) {
            throw CuentaAlreadyExistsException.porNumeroCuenta(cuentaDto.getNumeroCuenta());
        }

        validarExistenciaCliente(cuentaDto.getClienteId());

        Cuenta cuenta = convertirDtoAEntidad(cuentaDto);
        cuenta.setEstado(true);
        cuenta.setFechaCreacion(LocalDateTime.now());
        cuenta.setSaldoActual(cuenta.getSaldoInicial());

        Cuenta cuentaGuardada = cuentaRepository.save(cuenta);
        notificacionService.notificarCuentaCreada(cuentaGuardada.getNumeroCuenta(), cuentaGuardada.getClienteId());
    
        return convertirEntidadADto(cuentaGuardada);
    }

    /**
     * Actualizar cuenta
     */
    public CuentaDto actualizarCuenta(Long id, CuentaDto cuentaDto) {
        Cuenta cuentaExistente = cuentaRepository.findById(id)
                .orElseThrow(() -> CuentaNotFoundException.porId(id));

        if (!cuentaExistente.getClienteId().equals(cuentaDto.getClienteId())) {
            validarExistenciaCliente(cuentaDto.getClienteId());
        }

        actualizarCamposCuenta(cuentaExistente, cuentaDto);

        Cuenta cuentaActualizada = cuentaRepository.save(cuentaExistente);
        return convertirEntidadADto(cuentaActualizada);
    }

    @CacheEvict(value = {"cuentas", "cuentasByCliente"}, allEntries = true)
    public CuentaDto actualizarPorNumeroCuenta(String numeroCuenta, CuentaDto cuentaDto) {
        Cuenta cuentaExistente = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> CuentaNotFoundException.porNumeroCuenta(numeroCuenta));

        if (!cuentaExistente.getClienteId().equals(cuentaDto.getClienteId())) {
            validarExistenciaCliente(cuentaDto.getClienteId());
        }
        actualizarCamposCuenta(cuentaExistente, cuentaDto);

        Cuenta cuentaActualizada = cuentaRepository.save(cuentaExistente);
        return convertirEntidadADto(cuentaActualizada);
    }

    /**
     * Cambiar estado de cuenta (activar/desactivar)
     */
    public CuentaDto cambiarEstadoCuenta(Long id, Boolean estado) {
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> CuentaNotFoundException.porId(id));

        cuenta.setEstado(estado);
        cuenta.setFechaActualizacion(LocalDateTime.now());

        Cuenta cuentaActualizada = cuentaRepository.save(cuenta);
        return convertirEntidadADto(cuentaActualizada);
    }


    /**
     * Eliminar cuenta (eliminación lógica)
     */
    @CacheEvict(value = {"cuentas", "cuentasByCliente"}, allEntries = true)
    public void eliminarCuenta(Long id) {

        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> CuentaNotFoundException.porId(id));

        cuenta.setEstado(false);
        cuenta.setFechaActualizacion(LocalDateTime.now());
        cuentaRepository.save(cuenta);
    }

    public void eliminarCuentaFisicamente(Long id) {
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> CuentaNotFoundException.porId(id));

        if (cuenta.getMovimientos() != null && !cuenta.getMovimientos().isEmpty()) {
            throw new IllegalStateException("No se puede eliminar la cuenta porque tiene movimientos asociados.");
        }
        cuentaRepository.deleteById(id);
    }

    /**
     * Obtener cuenta por número de cuenta
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "cuentas", key = "#numeroCuenta")
    public CuentaDto obtenerCuentaPorNumero(String numeroCuenta) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> CuentaNotFoundException.porNumeroCuenta(numeroCuenta));
        return convertirEntidadADto(cuenta);
    }

    /**
     * Obtener todas las cuentas
     */
    @Transactional(readOnly = true)
    public List<CuentaDto> obtenerTodasLasCuentas() {
        return cuentaRepository.findAll()
                .stream()
                .map(this::convertirEntidadADto)
                .collect(Collectors.toList());
    }

    /**
     * Obtener cuentas por cliente
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "cuentasByCliente", key = "#clienteId")
    public List<CuentaDto> obtenerCuentasPorCliente(String clienteId) {
        List<Cuenta> cuentas = cuentaRepository.findByClienteId(clienteId);
        if (cuentas.isEmpty()) {
            throw CuentaNotFoundException.porCliente(clienteId);
        }
        return cuentas.stream()
                .map(this::convertirEntidadADto)
                .collect(Collectors.toList());
    }

    @CircuitBreaker(name = "clientService", fallbackMethod = "validarExistenciaClienteFallback")
    @Retry(name = "clientService")
    private void validarExistenciaCliente(String clienteId) {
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

            Mono<String> response = webClient.get()
                    .uri(clientServiceUrl + "/api/clientes/clienteId/" + clienteId)
                    .header("X-User-Username", username)
                    .header("X-User-Roles", roles)
                    .retrieve()
                    .bodyToMono(String.class);

            response.block();

        } catch (Exception e) {
            throw ClienteNotFoundException.porClienteId(clienteId);
        }
    }

    private void validarExistenciaClienteFallback(String clienteId, Exception e) {
        throw new ClienteNotFoundException(
                "El servicio de clientes no está disponible. Por favor, intente más tarde. Cliente ID: " + clienteId
        );
    }

    // Métodos auxiliares

    private Cuenta convertirDtoAEntidad(CuentaDto dto) {
        Cuenta cuenta = new Cuenta();
        cuenta.setNumeroCuenta(dto.getNumeroCuenta());
        cuenta.setTipoCuenta(dto.getTipoCuenta());
        cuenta.setSaldoInicial(dto.getSaldoInicial());
        cuenta.setSaldoActual(dto.getSaldoInicial());
        cuenta.setClienteId(dto.getClienteId());
        cuenta.setEstado(dto.getEstado() != null ? dto.getEstado() : true);
        return cuenta;
    }

    private CuentaDto convertirEntidadADto(Cuenta cuenta) {
        CuentaDto dto = new CuentaDto();
        dto.setCuentaId(cuenta.getCuentaId());
        dto.setNumeroCuenta(cuenta.getNumeroCuenta());
        dto.setTipoCuenta(cuenta.getTipoCuenta());
        dto.setSaldoInicial(cuenta.getSaldoInicial());
        dto.setSaldoActual(cuenta.getSaldoActual());
        dto.setEstado(cuenta.getEstado());
        dto.setClienteId(cuenta.getClienteId());
        dto.setFechaCreacion(cuenta.getFechaCreacion());
        dto.setFechaActualizacion(cuenta.getFechaActualizacion());
        return dto;
    }

    private void actualizarCamposCuenta(Cuenta cuenta, CuentaDto dto) {
        cuenta.setTipoCuenta(dto.getTipoCuenta());
        cuenta.setClienteId(dto.getClienteId());

        if (dto.getSaldoInicial() != null) {
            cuenta.setSaldoInicial(dto.getSaldoInicial());
        }

        if (dto.getEstado() != null) {
            cuenta.setEstado(dto.getEstado());
        }

        cuenta.setFechaActualizacion(LocalDateTime.now());
    }

}
