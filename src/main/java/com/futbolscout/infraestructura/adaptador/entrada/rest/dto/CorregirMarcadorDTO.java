package com.futbolscout.infraestructura.adaptador.entrada.rest.dto;

import jakarta.validation.constraints.Min;

public record CorregirMarcadorDTO(
        @Min(value = 0, message = "Los goles del local no pueden ser negativos")
        int golesLocal,

        @Min(value = 0, message = "Los goles del visitante no pueden ser negativos")
        int golesVisitante
) {}
