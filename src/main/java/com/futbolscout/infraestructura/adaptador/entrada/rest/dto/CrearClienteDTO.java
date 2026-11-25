package com.futbolscout.infraestructura.adaptador.entrada.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CrearClienteDTO(
        @NotBlank(message = "El DNI o RUC es obligatorio")
        @Size(min = 8, max = 20, message = "El documento debe tener entre 8 y 20 caracteres")
        String dniRuc,

        @NotBlank(message = "El nombre del cliente es obligatorio")
        String nombre,

        String apellido,
        String telefono,
        String email,
        String direccion
) {}
