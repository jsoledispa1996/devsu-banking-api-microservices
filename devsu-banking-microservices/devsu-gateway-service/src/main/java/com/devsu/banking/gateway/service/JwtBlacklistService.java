package com.devsu.banking.gateway.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Servicio para gestionar blacklist de tokens JWT usando memoria in-memory.
 * Permite revocar tokens antes de su expiración natural.
 */
@Slf4j
@Service
public class JwtBlacklistService {

    private static final String BLACKLIST_PREFIX = "jwt:blacklist:";
    private final Map<String, Long> blacklistedTokens = new ConcurrentHashMap<>();

    /**
     * Revoca un token JWT agregándolo a la blacklist
     * @param token Token JWT a revocar
     * @param expirationTime Tiempo restante hasta la expiración del token (en segundos)
     */
    public void revokeToken(String token, long expirationTime) {
        String key = BLACKLIST_PREFIX + token;
        long expirationTimestamp = Instant.now().getEpochSecond() + expirationTime;
        
        // Guardar token en blacklist con timestamp de expiración
        blacklistedTokens.put(key, expirationTimestamp);
        
        // Limpiar tokens expirados (housekeeping)
        cleanExpiredTokens();
        
        log.info("Token revocado y agregado a blacklist (expira en: {} segundos)", expirationTime);
    }

    /**
     * Verifica si un token está en la blacklist
     * @param token Token JWT a verificar
     * @return true si el token está revocado, false si es válido
     */
    public boolean isTokenBlacklisted(String token) {
        String key = BLACKLIST_PREFIX + token;
        Long expirationTimestamp = blacklistedTokens.get(key);
        
        if (expirationTimestamp != null) {
            // Verificar si el token aún está en período de blacklist
            if (Instant.now().getEpochSecond() < expirationTimestamp) {
                log.warn("Token encontrado en blacklist (revocado)");
                return true;
            } else {
                // Token expiró, removerlo
                blacklistedTokens.remove(key);
            }
        }
        
        return false;
    }

    /**
     * Obtiene el tiempo restante de un token en blacklist
     * @param token Token JWT
     * @return Segundos restantes, o -1 si no está en blacklist
     */
    public long getTokenBlacklistTTL(String token) {
        String key = BLACKLIST_PREFIX + token;
        Long expirationTimestamp = blacklistedTokens.get(key);
        
        if (expirationTimestamp != null) {
            long remaining = expirationTimestamp - Instant.now().getEpochSecond();
            return remaining > 0 ? remaining : -1;
        }
        
        return -1;
    }

    /**
     * Limpia manualmente un token de la blacklist (uso administrativo)
     * @param token Token a limpiar
     */
    public void removeTokenFromBlacklist(String token) {
        String key = BLACKLIST_PREFIX + token;
        blacklistedTokens.remove(key);
        log.info("Token removido manualmente de blacklist");
    }
    
    /**
     * Limpia tokens expirados de la blacklist (housekeeping interno)
     */
    private void cleanExpiredTokens() {
        long now = Instant.now().getEpochSecond();
        blacklistedTokens.entrySet().removeIf(entry -> entry.getValue() < now);
    }
}
