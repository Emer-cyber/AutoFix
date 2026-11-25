package com.futbolscout.infraestructura.adaptador.entrada.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record AbrirOrdenTrabajoDTO(
        @NotNull(message = "El ID del vehículo es obligatorio")
        Long vehiculoId,

        @NotBlank(message = "El motivo o falla reportada es obligatorio")
        String fallaReportada,

        LocalDateTime fechaEstimadaEntrega,
        String observaciones
) {}
