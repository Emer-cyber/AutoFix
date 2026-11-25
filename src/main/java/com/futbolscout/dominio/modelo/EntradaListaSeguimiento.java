package com.futbolscout.dominio.modelo;

import com.futbolscout.dominio.excepcion.ReglaNegocioExcepcion;
import java.time.LocalDateTime;

public class EntradaListaSeguimiento {
    private final Long id;
    private final Long visorId;
    private final Long jugadorId;
    private int calificacionRendimiento;
    private String notasScout;
    private final LocalDateTime fechaRegistro;

    public EntradaListaSeguimiento(Long id, Long visorId, Long jugadorId,
                                   int calificacionRendimiento, String notasScout,
                                   LocalDateTime fechaRegistro) {
        if (calificacionRendimiento < 1 || calificacionRendimiento > 10) {
            throw new ReglaNegocioExcepcion("La calificación de rendimiento debe estar entre 1 y 10");
        }
        if (visorId == null || jugadorId == null) {
            throw new ReglaNegocioExcepcion("El visor y el jugador son obligatorios");
        }
        this.id = id;
        this.visorId = visorId;
        this.jugadorId = jugadorId;
        this.calificacionRendimiento = calificacionRendimiento;
        this.notasScout = notasScout != null ? notasScout.trim() : "";
        this.fechaRegistro = fechaRegistro != null ? fechaRegistro : LocalDateTime.now();
    }

    public void actualizarNotas(int nuevaCalificacion, String nuevasNotas) {
        if (nuevaCalificacion < 1 || nuevaCalificacion > 10) {
            throw new ReglaNegocioExcepcion("La calificación de rendimiento debe estar entre 1 y 10");
        }
        this.calificacionRendimiento = nuevaCalificacion;
        this.notasScout = nuevasNotas != null ? nuevasNotas.trim() : "";
    }

    public Long getId() {
        return id;
    }

    public Long getVisorId() {
        return visorId;
    }

    public Long getJugadorId() {
        return jugadorId;
    }

    public int getCalificacionRendimiento() {
        return calificacionRendimiento;
    }

    public String getNotasScout() {
        return notasScout;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
}
