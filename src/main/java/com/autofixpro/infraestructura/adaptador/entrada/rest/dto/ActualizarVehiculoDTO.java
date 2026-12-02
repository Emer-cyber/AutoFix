package com.autofixpro.infraestructura.adaptador.entrada.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Schema(description = "DTO para actualización de datos de un vehículo por parte del Administrador")
public record ActualizarVehiculoDTO(
        @Schema(description = "Marca del fabricante", example = "Toyota")
        @NotBlank(message = "La marca es obligatoria")
        String marca,

        @Schema(description = "Modelo o línea", example = "Hilux 4x4 D-Cab")
        @NotBlank(message = "El modelo es obligatorio")
        String modelo,

        @Schema(description = "Año de fabricación", example = "2021")
        @NotNull(message = "El año es obligatorio")
        Integer anio,

        @Schema(description = "Color exterior", example = "Blanco Perlado")
        String color,

        @Schema(description = "Odómetro actual en kilómetros", example = "70500")
        @NotNull(message = "El kilometraje es obligatorio")
        @PositiveOrZero(message = "El kilometraje no puede ser negativo")
        Integer kilometraje,

        @Schema(description = "Número VIN / Chasis", example = "8AJBA3CD8E1234567")
        String numeroVin,
        String combustible
) {
}
