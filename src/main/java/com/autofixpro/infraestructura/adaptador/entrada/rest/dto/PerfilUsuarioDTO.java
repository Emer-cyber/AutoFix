package com.autofixpro.infraestructura.adaptador.entrada.rest.dto;
import com.autofixpro.dominio.modelo.Usuario;

public record PerfilUsuarioDTO(Long id, String username, String nombreCompleto, String email, String rol, boolean activo) {
    public static PerfilUsuarioDTO de(Usuario usuario) {
        return new PerfilUsuarioDTO(usuario.getId(), usuario.getUsername(), usuario.getNombreCompleto(),
                usuario.getEmail(), usuario.getRol().name(), usuario.isActivo());
    }
}
