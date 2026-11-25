package com.futbolscout.dominio.modelo;

import com.futbolscout.dominio.excepcion.ReglaNegocioExcepcion;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Torneo {
    private final Long id;
    private final String nombre;
    private final String categoria;
    private final LocalDate fechaInicio;
    private final LocalDate fechaFin;
    private EstadoTorneo estado;
    private final List<Long> equiposIds;

    public Torneo(Long id, String nombre, String categoria, LocalDate fechaInicio, LocalDate fechaFin,
                  EstadoTorneo estado, List<Long> equiposIds) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("El nombre del torneo no puede estar vacío");
        }
        if (fechaInicio != null && fechaFin != null && fechaFin.isBefore(fechaInicio)) {
            throw new ReglaNegocioExcepcion("La fecha de fin no puede ser anterior a la fecha de inicio");
        }
        this.id = id;
        this.nombre = nombre.trim();
        this.categoria = categoria != null ? categoria.trim() : "Sub-17";
        this.fechaInicio = fechaInicio != null ? fechaInicio : LocalDate.now();
        this.fechaFin = fechaFin != null ? fechaFin : this.fechaInicio.plusMonths(3);
        this.estado = estado != null ? estado : EstadoTorneo.CONFIGURACION;
        this.equiposIds = equiposIds != null ? new ArrayList<>(equiposIds) : new ArrayList<>();
    }

    public void agregarEquipo(Long equipoId) {
        if (estado != EstadoTorneo.CONFIGURACION) {
            throw new ReglaNegocioExcepcion("Solo se pueden agregar equipos cuando el torneo está en configuración");
        }
        if (equipoId == null) {
            throw new ReglaNegocioExcepcion("El ID del equipo no puede ser nulo");
        }
        if (equiposIds.contains(equipoId)) {
            throw new ReglaNegocioExcepcion("El equipo ya se encuentra registrado en el torneo");
        }
        equiposIds.add(equipoId);
    }

    public void iniciarTorneo() {
        if (equiposIds.size() < 2) {
            throw new ReglaNegocioExcepcion("El torneo necesita al menos 2 equipos para iniciar");
        }
        this.estado = EstadoTorneo.EN_CURSO;
    }

    public void finalizarTorneo() {
        this.estado = EstadoTorneo.FINALIZADO;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public EstadoTorneo getEstado() {
        return estado;
    }

    public List<Long> getEquiposIds() {
        return Collections.unmodifiableList(equiposIds);
    }
}
