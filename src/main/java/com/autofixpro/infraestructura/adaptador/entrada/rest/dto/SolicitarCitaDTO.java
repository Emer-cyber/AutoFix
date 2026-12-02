package com.autofixpro.infraestructura.adaptador.entrada.rest.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record SolicitarCitaDTO(
        @NotBlank(message = "La placa es obligatoria")
        String placa,

        @NotBlank(message = "El motivo de la falla o síntoma es obligatorio")
        String motivoFalla,

        LocalDate fechaDeseada,
        String turnoDeseado,

        // Campos para vehículo o cliente nuevo
        String nombreCliente,
        String telefono,
        String marca,
        String modelo,
        Integer anio,
        Integer kilometraje,
        @jakarta.validation.constraints.NotBlank String documento,
        String combustible
) {}
