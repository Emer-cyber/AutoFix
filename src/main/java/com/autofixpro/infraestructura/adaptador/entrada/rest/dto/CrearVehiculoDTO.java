package com.autofixpro.infraestructura.adaptador.entrada.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record CrearVehiculoDTO(
        @NotBlank(message = "La placa es obligatoria")
        String placa,

        @NotBlank(message = "La marca es obligatoria")
        String marca,

        @NotBlank(message = "El modelo es obligatorio")
        String modelo,

        Integer anio,
        String color,

        @PositiveOrZero(message = "El kilometraje no puede ser negativo")
        Integer kilometraje,

        String numeroVin,

        @NotNull(message = "El ID del cliente propietario es obligatorio")
        Long clienteId,
        String combustible
) {}
