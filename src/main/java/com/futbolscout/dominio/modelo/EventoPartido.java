package com.futbolscout.dominio.modelo;

import com.futbolscout.dominio.excepcion.ReglaNegocioExcepcion;

public class EventoPartido {
    private final Long id;
    private final Long partidoId;
    private final int minuto;
    private final TipoEventoPartido tipo;
    private final Long jugadorId;
    private final Long equipoId;
    private final String detalle;

    public EventoPartido(Long id, Long partidoId, int minuto, TipoEventoPartido tipo,
                         Long jugadorId, Long equipoId, String detalle) {
        if (minuto < 1 || minuto > 120) {
            throw new ReglaNegocioExcepcion("El minuto de la incidencia debe estar entre 1 y 120");
        }
        if (tipo == null) {
            throw new ReglaNegocioExcepcion("El tipo de evento no puede ser nulo");
        }
        this.id = id;
        this.partidoId = partidoId;
        this.minuto = minuto;
        this.tipo = tipo;
        this.jugadorId = jugadorId;
        this.equipoId = equipoId;
        this.detalle = detalle != null ? detalle.trim() : "";
    }

    public Long getId() {
        return id;
    }

    public Long getPartidoId() {
        return partidoId;
    }

    public int getMinuto() {
        return minuto;
    }

    public TipoEventoPartido getTipo() {
        return tipo;
    }

    public Long getJugadorId() {
        return jugadorId;
    }

    public Long getEquipoId() {
        return equipoId;
    }

    public String getDetalle() {
        return detalle;
    }
}
