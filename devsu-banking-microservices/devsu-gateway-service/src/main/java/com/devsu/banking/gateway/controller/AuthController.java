package com.devsu.banking.gateway.controller;

import com.devsu.banking.gateway.security.JwtTokenProvider;
import com.devsu.banking.gateway.service.JwtBlacklistService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtTokenProvider jwtTokenProvider;
    private final JwtBlacklistService jwtBlacklistService;

    public AuthController(JwtTokenProvider jwtTokenProvider, JwtBlacklistService jwtBlacklistService) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.jwtBlacklistService = jwtBlacklistService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        Authentication authentication;
        if ("admin".equals(loginRequest.getUsername())) {
            authentication = new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(),
                    null,
                    Arrays.asList(new SimpleGrantedAuthority("ROLE_ADMIN"))
            );
        } else {
            authentication = new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(),
                    null,
                    Arrays.asList(new SimpleGrantedAuthority("ROLE_USER"))
            );
        }

        String token = jwtTokenProvider.generateToken(authentication);

        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        response.put("type", "Bearer");
        response.put("username", loginRequest.getUsername());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String token) {
        String jwt = token.replace("Bearer ", "");
        
        // Verificar si está en blacklist
        if (jwtBlacklistService.isTokenBlacklisted(jwt)) {
            Map<String, Object> response = new HashMap<>();
            response.put("valid", false);
            response.put("reason", "Token revoked");
            return ResponseEntity.status(401).body(response);
        }
        
        boolean isValid = jwtTokenProvider.validateToken(jwt);
        
        Map<String, Object> response = new HashMap<>();
        response.put("valid", isValid);
        if (isValid) {
            response.put("username", jwtTokenProvider.getUsernameFromToken(jwt));
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint para revocar (logout) un token JWT
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String token) {
        String jwt = token.replace("Bearer ", "");
        
        // Obtener tiempo de expiración del token
        long expirationTime = jwtTokenProvider.getExpirationTimeInSeconds(jwt);
        
        if (expirationTime > 0) {
            // Agregar a blacklist con TTL
            jwtBlacklistService.revokeToken(jwt, expirationTime);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Logout exitoso. Token revocado.");
            response.put("expiresIn", expirationTime + " segundos");
            
            return ResponseEntity.ok(response);
        } else {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Token ya expirado o inválido");
            return ResponseEntity.badRequest().body(response);
        }
    }
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class LoginRequest {
    private String username;
    private String password;
}
