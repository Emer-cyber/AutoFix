package com.futbolscout.infraestructura.adaptador.entrada.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record AgregarServicioDTO(
        @NotBlank(message = "La descripción del servicio es obligatoria")
        String descripcion,

        @NotNull(message = "El costo del servicio es obligatorio")
        @PositiveOrZero(message = "El costo no puede ser negativo")
        BigDecimal costo
) {}
