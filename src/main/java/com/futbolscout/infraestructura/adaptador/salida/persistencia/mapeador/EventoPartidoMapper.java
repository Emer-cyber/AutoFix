package com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador;

import com.futbolscout.dominio.modelo.EventoPartido;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.EventoPartidoEntity;

public class EventoPartidoMapper {

    public static EventoPartidoEntity aEntidad(EventoPartido dominio) {
        if (dominio == null) return null;
        return new EventoPartidoEntity(
                dominio.getId(),
                dominio.getPartidoId(),
                dominio.getMinuto(),
                dominio.getTipo(),
                dominio.getJugadorId(),
                dominio.getEquipoId(),
                dominio.getDetalle()
        );
    }

    public static EventoPartido aDominio(EventoPartidoEntity entidad) {
        if (entidad == null) return null;
        return new EventoPartido(
                entidad.getId(),
                entidad.getPartidoId(),
                entidad.getMinuto(),
                entidad.getTipo(),
                entidad.getJugadorId(),
                entidad.getEquipoId(),
                entidad.getDetalle()
        );
    }
}
