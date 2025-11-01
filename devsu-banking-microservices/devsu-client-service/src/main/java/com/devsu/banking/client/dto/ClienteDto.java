package com.devsu.banking.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Positive;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClienteDto {

    private Long personaId;

    @NotBlank(message = "El nombre es requerido")
    private String nombre;

    @Pattern(regexp = "^(Masculino|Femenino)$", message = "El género debe ser M, F, Masculino o Femenino")
    private String genero;

    @NotNull(message = "La edad es requerida")
    @Positive(message = "La edad debe ser un número positivo")
    private Integer edad;

    @NotBlank(message = "La identificación es requerida")
    private String identificacion;

    @NotBlank(message = "La dirección es requerida")
    private String direccion;

    @Pattern(regexp = "^[0-9]{9,15}$", message = "El teléfono debe contener entre 9 y 15 dígitos")
    private String telefono;

    @NotBlank(message = "El clienteId es requerido")
    private String clienteId;

    @NotBlank(message = "La contraseña es requerida")
    private String contrasena;

    private Boolean estado;
}
