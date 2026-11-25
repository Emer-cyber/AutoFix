package com.futbolscout.dominio.modelo;

import com.futbolscout.dominio.excepcion.ReglaNegocioExcepcion;

public class Equipo {
    private final Long id;
    private final String nombre;
    private final String ciudad;
    private final String categoria;
    private final String escudoUrl;

    public Equipo(Long id, String nombre, String ciudad, String categoria, String escudoUrl) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("El nombre del equipo no puede estar vacío");
        }
        this.id = id;
        this.nombre = nombre.trim();
        this.ciudad = ciudad != null ? ciudad.trim() : "";
        this.categoria = categoria != null ? categoria.trim() : "Libre";
        this.escudoUrl = (escudoUrl != null && !escudoUrl.trim().isEmpty())
                ? escudoUrl.trim()
                : "/img/escudos/escudo-blanco.svg";
    }

    public Equipo(Long id, String nombre, String ciudad, String categoria) {
        this(id, nombre, ciudad, categoria, null);
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCiudad() {
        return ciudad;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getEscudoUrl() {
        return escudoUrl;
    }
}
