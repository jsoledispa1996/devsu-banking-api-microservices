package com.devsu.banking.client.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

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
                .antMatchers("/api/clientes/health").permitAll()
                
                // GET requests - both ROLE_USER and ROLE_ADMIN
                .antMatchers(HttpMethod.GET, "/api/clientes/**").hasAnyRole("USER", "ADMIN")
                
                // POST, PUT, DELETE, PATCH - only ROLE_ADMIN
                .antMatchers(HttpMethod.POST, "/api/clientes/**").hasRole("ADMIN")
                .antMatchers(HttpMethod.PUT, "/api/clientes/**").hasRole("ADMIN")
                .antMatchers(HttpMethod.PATCH, "/api/clientes/**").hasRole("ADMIN")
                .antMatchers(HttpMethod.DELETE, "/api/clientes/**").hasRole("ADMIN")
                
                .anyRequest().authenticated()
                .and()
                .addFilterBefore(new HeaderAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        http.headers().frameOptions().sameOrigin();

        return http.build();
    }
}
