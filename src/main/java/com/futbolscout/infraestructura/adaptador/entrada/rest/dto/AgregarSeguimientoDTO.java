package com.futbolscout.infraestructura.adaptador.entrada.rest.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AgregarSeguimientoDTO(
        @NotNull(message = "El ID del jugador es obligatorio")
        Long jugadorId,

        @Min(value = 1, message = "La calificación mínima es 1")
        @Max(value = 10, message = "La calificación máxima es 10")
        int calificacion,

        String notas
) {}
