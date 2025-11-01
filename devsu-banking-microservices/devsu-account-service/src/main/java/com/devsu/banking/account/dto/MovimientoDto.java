package com.devsu.banking.account.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoDto {

    private Long movimientoId;
    private LocalDateTime fecha;

    @NotBlank(message = "El tipo de movimiento es requerido")
    @Pattern(regexp = "^(DEPOSITO|RETIRO)$", message = "El tipo de movimiento debe ser 'DEPOSITO' o 'RETIRO'")
    private String tipoMovimiento;

    @NotNull(message = "El valor es requerido")
    @DecimalMin(value = "0.01", message = "El valor debe ser mayor a 0")
    private BigDecimal valor;

    private BigDecimal saldo;
    private String descripcion;

    @NotBlank(message = "El número de cuenta es requerido")
    private String numeroCuenta;

    private Long cuentaId;
}
