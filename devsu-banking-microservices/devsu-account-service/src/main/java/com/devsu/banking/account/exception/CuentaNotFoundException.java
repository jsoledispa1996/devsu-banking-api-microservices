package com.devsu.banking.account.exception;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;

@Getter
public class CuentaNotFoundException extends RuntimeException {
    
    private final String errorCode;
    private final LocalDateTime timestamp;
    private final Map<String, Object> details;

    public static CuentaNotFoundException porId(Long id) {
        return new CuentaNotFoundException(
            "CUENTA_NOT_FOUND",
            "Cuenta no encontrada",
            Map.of("cuentaId", id, "searchType", "id")
        );
    }

    public static CuentaNotFoundException porNumeroCuenta(String numeroCuenta) {
        return new CuentaNotFoundException(
            "CUENTA_NOT_FOUND",
            "Cuenta no encontrada",
            Map.of("numeroCuenta", numeroCuenta, "searchType", "numeroCuenta")
        );
    }

    public static CuentaNotFoundException porCliente(String clienteId) {
        return new CuentaNotFoundException(
            "CUENTA_NOT_FOUND",
            "No se encontraron cuentas para el cliente",
            Map.of("clienteId", clienteId, "searchType", "cliente")
        );
    }

    public CuentaNotFoundException(String mensaje) {
        this("CUENTA_NOT_FOUND", mensaje, Collections.emptyMap());
    }

    private CuentaNotFoundException(String errorCode, String mensaje, Map<String, Object> details) {
        super(mensaje);
        this.errorCode = errorCode;
        this.timestamp = LocalDateTime.now();
        this.details = Collections.unmodifiableMap(details);
    }
}
