package com.futbolscout.infraestructura.adaptador.entrada.rest.dto;

import com.futbolscout.dominio.modelo.EstadoOrdenTrabajo;
import jakarta.validation.constraints.NotNull;

public record CambiarEstadoOTDTO(
        @NotNull(message = "El nuevo estado es obligatorio")
        EstadoOrdenTrabajo estado
) {}
