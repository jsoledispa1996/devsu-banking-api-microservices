package com.devsu.banking.client.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Entity
@Table(name = "ba_clientes")
@PrimaryKeyJoinColumn(name = "cl_id_persona")
@Getter
@Setter
@NoArgsConstructor
public class Cliente extends Persona {

    @NotBlank(message = "El clienteId es requerido")
    @Column(name = "cl_id_cliente", nullable = false, unique = true, length = 20)
    private String clienteId;

    @NotBlank(message = "La contraseña es requerida")
    @Column(name = "cl_contrasena", nullable = false, length = 255)
    private String contrasena;

    @NotNull(message = "El estado es requerido")
    @Column(name = "cl_estado", nullable = false)
    private Boolean estado = true; // Por defecto activo

    public Cliente(String nombre, String genero, Integer edad, String identificacion,
                   String direccion, String telefono, String clienteId, String contrasena, Boolean estado) {
        super(null, nombre, genero, edad, identificacion, direccion, telefono);
        this.clienteId = clienteId;
        this.contrasena = contrasena;
        this.estado = estado != null ? estado : true;
    }
}
