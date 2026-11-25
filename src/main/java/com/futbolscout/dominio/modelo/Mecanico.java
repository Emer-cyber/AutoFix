package com.futbolscout.dominio.modelo;

/**
 * Modelo de dominio puro para el Personal Técnico / Mecánico del taller.
 */
public class Mecanico {
    private Long id;
    private Long usuarioId;
    private String nombre;
    private String apellido;
    private EspecialidadMecanico especialidad;
    private String telefono;
    private String email;
    private boolean activo;

    public Mecanico() {
        this.activo = true;
    }

    public Mecanico(Long id, Long usuarioId, String nombre, String apellido, EspecialidadMecanico especialidad, String telefono, String email, boolean activo) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.nombre = nombre;
        this.apellido = apellido;
        this.especialidad = especialidad;
        this.telefono = telefono;
        this.email = email;
        this.activo = activo;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public EspecialidadMecanico getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(EspecialidadMecanico especialidad) {
        this.especialidad = especialidad;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
