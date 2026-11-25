package com.futbolscout.infraestructura.adaptador.entrada.rest.dto;

import jakarta.validation.constraints.NotNull;

public record RegistrarEquipoTorneoDTO(
        @NotNull(message = "El ID del equipo es obligatorio")
        Long equipoId
) {}
