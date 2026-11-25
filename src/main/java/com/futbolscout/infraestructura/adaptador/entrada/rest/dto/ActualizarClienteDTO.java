package com.futbolscout.infraestructura.adaptador.entrada.rest.dto;

public record ActualizarClienteDTO(
        String dniRuc,
        String nombre,
        String apellido,
        String telefono,
        String email,
        String direccion
) {}
