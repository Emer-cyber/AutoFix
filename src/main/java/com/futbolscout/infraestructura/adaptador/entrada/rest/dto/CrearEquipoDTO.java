package com.futbolscout.infraestructura.adaptador.entrada.rest.dto;

import jakarta.validation.constraints.NotBlank;

public record CrearEquipoDTO(
        @NotBlank(message = "El nombre del equipo es obligatorio")
        String nombre,

        String ciudad,
        String categoria,
        String escudoUrl
) {
    public CrearEquipoDTO(String nombre, String ciudad, String categoria) {
        this(nombre, ciudad, categoria, null);
    }
}
