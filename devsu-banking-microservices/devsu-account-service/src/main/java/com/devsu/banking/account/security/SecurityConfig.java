package com.devsu.banking.account.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors()
                .and()
                .csrf().disable()
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authorizeRequests()
                // Public endpoints
                .antMatchers("/actuator/health", "/swagger-ui/**", "/v3/api-docs/**", "/h2-console/**").permitAll()
                .antMatchers("/api/cuentas/health", "/api/movimientos/health", "/api/reportes/health").permitAll()
                
                // GET requests - both ROLE_USER and ROLE_ADMIN
                .antMatchers(HttpMethod.GET, "/api/cuentas/**", "/api/movimientos/**", "/api/reportes/**").hasAnyRole("USER", "ADMIN")
                
                // POST, PUT, DELETE, PATCH - only ROLE_ADMIN
                .antMatchers(HttpMethod.POST, "/api/cuentas/**", "/api/movimientos/**").hasRole("ADMIN")
                .antMatchers(HttpMethod.PUT, "/api/cuentas/**", "/api/movimientos/**").hasRole("ADMIN")
                .antMatchers(HttpMethod.PATCH, "/api/cuentas/**", "/api/movimientos/**").hasRole("ADMIN")
                .antMatchers(HttpMethod.DELETE, "/api/cuentas/**", "/api/movimientos/**").hasRole("ADMIN")
                
                .anyRequest().authenticated()
                .and()
                .addFilterBefore(new HeaderAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        http.headers().frameOptions().sameOrigin();

        return http.build();
    }
}
