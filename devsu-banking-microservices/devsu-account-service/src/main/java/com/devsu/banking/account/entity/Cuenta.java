package com.devsu.banking.account.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ba_cuentas")
@Getter
@Setter
@NoArgsConstructor
public class Cuenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cu_id_cuenta")
    private Long cuentaId;

    @NotBlank(message = "El número de cuenta es requerido")
    @Column(name = "cu_numero_cuenta", nullable = false, unique = true, length = 20)
    private String numeroCuenta;

    @NotBlank(message = "El tipo de cuenta es requerido")
    @Pattern(regexp = "^(AHORRO|CORRIENTE)$", message = "El tipo de cuenta debe ser 'AHORRO' o 'CORRIENTE'")
    @Column(name = "cu_tipo_cuenta", nullable = false, length = 20)
    private String tipoCuenta;

    @NotNull(message = "El saldo inicial es requerido")
    @DecimalMin(value = "0.0", inclusive = true, message = "El saldo inicial no puede ser negativo")
    @Column(name = "cu_saldo_inicial", nullable = false, precision = 15, scale = 2)
    private BigDecimal saldoInicial;

    @NotNull(message = "El saldo actual es requerido")
    @Column(name = "cu_saldo_actual", nullable = false, precision = 15, scale = 2)
    private BigDecimal saldoActual;

    @NotNull(message = "El estado es requerido")
    @Column(name = "cu_estado", nullable = false)
    private Boolean estado;

    @NotBlank(message = "El ID del cliente es requerido")
    @Column(name = "cu_id_cliente", nullable = false, length = 20)
    private String clienteId;

    @Column(name = "cu_fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "cu_fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    // Relación uno a muchos con movimientos
    @OneToMany(mappedBy = "cuenta", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Movimiento> movimientos = new ArrayList<>();

    public void actualizarSaldo(BigDecimal nuevoSaldo) {
        this.saldoActual = nuevoSaldo;
        this.fechaActualizacion = LocalDateTime.now();
    }
}
