package com.autofixpro.infraestructura.adaptador.entrada.rest.dto;

public record ConfirmarCitaDTO(
        java.time.LocalDate fecha,
        String horaConfirmada,
        String mensajeRespuesta
) {}
