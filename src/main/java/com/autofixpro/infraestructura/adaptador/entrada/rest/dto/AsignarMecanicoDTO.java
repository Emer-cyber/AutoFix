package com.autofixpro.infraestructura.adaptador.entrada.rest.dto;

import jakarta.validation.constraints.NotNull;

public record AsignarMecanicoDTO(
        @NotNull(message = "El ID del mecánico es obligatorio")
        Long mecanicoId,

        String diagnosticoInicial
) {}
