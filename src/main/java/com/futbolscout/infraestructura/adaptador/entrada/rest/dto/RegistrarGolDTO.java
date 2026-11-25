package com.futbolscout.infraestructura.adaptador.entrada.rest.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RegistrarGolDTO(
        Long jugadorId,

        @NotNull(message = "El ID del equipo autor del gol es obligatorio")
        Long equipoId,

        @Min(value = 1, message = "El minuto debe ser mínimo 1")
        @Max(value = 120, message = "El minuto no puede exceder 120")
        int minuto
) {}
