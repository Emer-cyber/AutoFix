package com.futbolscout.infraestructura.adaptador.entrada.rest.dto;

import com.futbolscout.dominio.modelo.PieHabil;
import com.futbolscout.dominio.modelo.PosicionJugador;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CrearJugadorDTO(
        Long equipoId,

        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotBlank(message = "El apellido es obligatorio")
        String apellido,

        @Min(value = 10, message = "La edad mínima es 10")
        @Max(value = 60, message = "La edad máxima es 60")
        int edad,

        @Min(value = 1, message = "El dorsal mínimo es 1")
        @Max(value = 99, message = "El dorsal máximo es 99")
        int dorsal,

        @NotNull(message = "La posición es obligatoria")
        PosicionJugador posicion,

        PieHabil pieHabil,
        double estaturaMetros
) {}
