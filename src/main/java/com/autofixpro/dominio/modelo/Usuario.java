package com.autofixpro.dominio.modelo;

import com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion;

public class Usuario {
    private final Long id;
    private final String username;
    private final String passwordHash;
    private final String nombreCompleto;
    private final String email;
    private final Rol rol;
    private final boolean activo;

    public Usuario(Long id, String username, String passwordHash, String nombreCompleto,
                   String email, Rol rol, boolean activo) {
        if (username == null || username.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("El nombre de usuario no puede estar vacío");
        }
        if (email == null || !email.contains("@")) {
            throw new ReglaNegocioExcepcion("El correo electrónico debe ser válido");
        }
        this.id = id;
        this.username = username.trim().toLowerCase();
        this.passwordHash = passwordHash;
        this.nombreCompleto = nombreCompleto != null ? nombreCompleto.trim() : username;
        this.email = email.trim().toLowerCase();
        this.rol = rol != null ? rol : Rol.CLIENTE;
        this.activo = activo;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getEmail() {
        return email;
    }

    public Rol getRol() {
        return rol;
    }

    public boolean isActivo() {
        return activo;
    }
}
