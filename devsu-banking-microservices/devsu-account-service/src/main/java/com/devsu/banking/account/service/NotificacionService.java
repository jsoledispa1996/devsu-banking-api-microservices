package com.devsu.banking.account.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class NotificacionService {

    /**
     * Enviar notificación asíncrona cuando se crea una cuenta
     */
    @Async("taskExecutor")
    public CompletableFuture<Void> notificarCuentaCreada(String numeroCuenta, String clienteId) {
        log.info("Enviando notificación de cuenta creada: {} para cliente: {}", numeroCuenta, clienteId);
        
        // Simulación de envío de notificación (email, SMS, etc.)
        try {
            Thread.sleep(1000); // Simula procesamiento
            log.info("Notificación de cuenta creada enviada exitosamente");
        } catch (InterruptedException e) {
            log.error("Error al enviar notificación de cuenta creada", e);
            Thread.currentThread().interrupt();
        }
        
        return CompletableFuture.completedFuture(null);
    }

    /**
     * Enviar notificación asíncrona cuando se realiza un movimiento
     */
    @Async("taskExecutor")
    public CompletableFuture<Void> notificarMovimiento(String numeroCuenta, String tipoMovimiento, 
                                                       BigDecimal valor, BigDecimal saldoActual) {
        log.info("Enviando notificación de movimiento - Cuenta: {}, Tipo: {}, Valor: {}, Saldo: {}",
                numeroCuenta, tipoMovimiento, valor, saldoActual);
        
        try {
            Thread.sleep(500); // Simula procesamiento
            log.info("Notificación de movimiento enviada exitosamente");
        } catch (InterruptedException e) {
            log.error("Error al enviar notificación de movimiento", e);
            Thread.currentThread().interrupt();
        }
        
        return CompletableFuture.completedFuture(null);
    }

    /**
     * Enviar alerta asíncrona de saldo bajo
     */
    @Async("taskExecutor")
    public CompletableFuture<Void> alertaSaldoBajo(String numeroCuenta, String clienteId, BigDecimal saldoActual) {
        log.warn("ALERTA: Saldo bajo en cuenta {} del cliente {}. Saldo actual: {}", 
                numeroCuenta, clienteId, saldoActual);
        
        try {
            Thread.sleep(500); // Simula envío de alerta
            log.info("Alerta de saldo bajo enviada exitosamente");
        } catch (InterruptedException e) {
            log.error("Error al enviar alerta de saldo bajo", e);
            Thread.currentThread().interrupt();
        }
        
        return CompletableFuture.completedFuture(null);
    }
}
