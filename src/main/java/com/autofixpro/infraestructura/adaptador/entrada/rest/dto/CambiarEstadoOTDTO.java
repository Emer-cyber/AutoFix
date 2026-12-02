package com.autofixpro.infraestructura.adaptador.entrada.rest.dto;

import com.autofixpro.dominio.modelo.EstadoOrdenTrabajo;
import jakarta.validation.constraints.NotNull;

public record CambiarEstadoOTDTO(
        @NotNull(message = "El nuevo estado es obligatorio")
        EstadoOrdenTrabajo estado
) {}
