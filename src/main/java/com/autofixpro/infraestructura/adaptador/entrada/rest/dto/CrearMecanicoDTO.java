package com.autofixpro.infraestructura.adaptador.entrada.rest.dto;

import com.autofixpro.dominio.modelo.EspecialidadMecanico;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CrearMecanicoDTO(
        Long usuarioId,

        @NotBlank(message = "El nombre del mecánico es obligatorio")
        String nombre,

        @NotBlank(message = "El apellido del mecánico es obligatorio")
        String apellido,

        @NotNull(message = "La especialidad técnica es obligatoria")
        EspecialidadMecanico especialidad,

        String telefono,
        String email
) {}
