package com.futbolscout.infraestructura.adaptador.entrada.rest.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AgregarRepuestoOTDTO(
        @NotNull(message = "El ID del repuesto es obligatorio")
        Long repuestoId,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser al menos 1")
        Integer cantidad
) {}
