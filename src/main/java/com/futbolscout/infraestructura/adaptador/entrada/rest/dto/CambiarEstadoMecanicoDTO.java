package com.futbolscout.infraestructura.adaptador.entrada.rest.dto;

import jakarta.validation.constraints.NotNull;

public record CambiarEstadoMecanicoDTO(
        @NotNull(message = "El estado activo es obligatorio")
        Boolean activo
) {}
