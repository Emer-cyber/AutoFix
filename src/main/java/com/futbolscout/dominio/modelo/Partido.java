package com.futbolscout.dominio.modelo;

import com.futbolscout.dominio.excepcion.ReglaNegocioExcepcion;
import java.time.LocalDateTime;
import java.util.Objects;

public class Partido {
    private final Long id;
    private final Long torneoId;
    private final int jornada;
    private final Long equipoLocalId;
    private final Long equipoVisitanteId;
    private int golesLocal;
    private int golesVisitante;
    private EstadoPartido estado;
    private final LocalDateTime fechaHora;

    public Partido(Long id, Long torneoId, int jornada, Long equipoLocalId, Long equipoVisitanteId,
                   int golesLocal, int golesVisitante, EstadoPartido estado, LocalDateTime fechaHora) {
        if (Objects.equals(equipoLocalId, equipoVisitanteId)) {
            throw new ReglaNegocioExcepcion("Un equipo no puede jugar contra sí mismo");
        }
        if (jornada < 1) {
            throw new ReglaNegocioExcepcion("La jornada debe ser mayor o igual a 1");
        }
        this.id = id;
        this.torneoId = torneoId;
        this.jornada = jornada;
        this.equipoLocalId = equipoLocalId;
        this.equipoVisitanteId = equipoVisitanteId;
        this.golesLocal = Math.max(0, golesLocal);
        this.golesVisitante = Math.max(0, golesVisitante);
        this.estado = estado != null ? estado : EstadoPartido.PROGRAMADO;
        this.fechaHora = fechaHora != null ? fechaHora : LocalDateTime.now();
    }

    public void iniciar() {
        if (this.estado == EstadoPartido.FINALIZADO) {
            throw new ReglaNegocioExcepcion("No se puede iniciar un partido que ya fue finalizado");
        }
        this.estado = EstadoPartido.EN_JUEGO;
    }

    public void registrarGolLocal() {
        validarPartidoEnJuego();
        this.golesLocal++;
    }

    public void registrarGolVisitante() {
        validarPartidoEnJuego();
        this.golesVisitante++;
    }

    public void corregirMarcador(int nuevoGolesLocal, int nuevoGolesVisitante) {
        if (nuevoGolesLocal < 0 || nuevoGolesVisitante < 0) {
            throw new ReglaNegocioExcepcion("Los goles no pueden ser negativos");
        }
        this.golesLocal = nuevoGolesLocal;
        this.golesVisitante = nuevoGolesVisitante;
    }

    public void finalizar() {
        this.estado = EstadoPartido.FINALIZADO;
    }

    private void validarPartidoEnJuego() {
        if (this.estado != EstadoPartido.EN_JUEGO) {
            throw new ReglaNegocioExcepcion("Solo se pueden registrar incidencias mientras el partido está EN_JUEGO");
        }
    }

    public Long getId() {
        return id;
    }

    public Long getTorneoId() {
        return torneoId;
    }

    public int getJornada() {
        return jornada;
    }

    public Long getEquipoLocalId() {
        return equipoLocalId;
    }

    public Long getEquipoVisitanteId() {
        return equipoVisitanteId;
    }

    public int getGolesLocal() {
        return golesLocal;
    }

    public int getGolesVisitante() {
        return golesVisitante;
    }

    public EstadoPartido getEstado() {
        return estado;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }
}
