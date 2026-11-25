package com.futbolscout.infraestructura.adaptador.entrada.rest.dto;

public record TokenResponseDTO(
        String token,
        String tipoToken,
        String username,
        String nombreCompleto,
        String rol
) {
    public static TokenResponseDTO de(String token, String username, String nombreCompleto, String rol) {
        return new TokenResponseDTO(token, "Bearer", username, nombreCompleto, rol);
    }
}
