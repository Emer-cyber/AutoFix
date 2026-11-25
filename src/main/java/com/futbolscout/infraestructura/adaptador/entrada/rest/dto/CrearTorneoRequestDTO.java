package com.futbolscout.infraestructura.adaptador.entrada.rest.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record CrearTorneoRequestDTO(
        @NotBlank(message = "El nombre del torneo es obligatorio")
        String nombre,

        String categoria,
        LocalDate fechaInicio,
        LocalDate fechaFin
) {}
