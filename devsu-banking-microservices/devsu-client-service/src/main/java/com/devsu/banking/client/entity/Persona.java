package com.devsu.banking.client.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Positive;

@Entity
@Table(name = "ba_personas")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Persona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pe_id_persona")
    private Long personaId;

    @NotBlank(message = "El nombre es requerido")
    @Column(name = "pe_nombre", nullable = false, length = 255)
    private String nombre;

    @NotBlank(message = "El género es requerido")
    @Pattern(regexp = "^(Masculino|Femenino)$", message = "El género debe ser Masculino o Femenino")
    @Column(name = "pe_genero", nullable = false, length = 10)
    private String genero;

    @NotNull(message = "La edad es requerida")
    @Positive(message = "La edad debe ser un número positivo")
    @Column(name = "pe_edad", nullable = false)
    private Integer edad;

    @NotBlank(message = "La identificación es requerida")
    @Column(name = "pe_identificacion", nullable = false, unique = true, length = 20)
    private String identificacion;

    @NotBlank(message = "La dirección es requerida")
    @Column(name = "pe_direccion", nullable = false, length = 255)
    private String direccion;

    @NotBlank(message = "El teléfono es requerido")
    @Pattern(regexp = "^[0-9]{9,15}$", message = "El teléfono debe contener entre 9 y 15 dígitos")
    @Column(name = "pe_telefono", nullable = false, length = 15)
    private String telefono;
}
