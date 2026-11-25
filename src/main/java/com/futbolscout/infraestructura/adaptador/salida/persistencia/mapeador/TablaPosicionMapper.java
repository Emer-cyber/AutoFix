package com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador;

import com.futbolscout.dominio.modelo.EntradaTablaPosicion;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.TablaPosicionEntity;

public class TablaPosicionMapper {

    public static TablaPosicionEntity aEntidad(EntradaTablaPosicion dominio) {
        if (dominio == null) return null;
        return new TablaPosicionEntity(
                dominio.getId(),
                dominio.getTorneoId(),
                dominio.getEquipoId(),
                dominio.getNombreEquipo(),
                dominio.getPartidosJugados(),
                dominio.getPartidosGanados(),
                dominio.getPartidosEmpatados(),
                dominio.getPartidosPerdidos(),
                dominio.getGolesAFavor(),
                dominio.getGolesEnContra(),
                dominio.getDiferenciaGoles(),
                dominio.getPuntos()
        );
    }

    public static EntradaTablaPosicion aDominio(TablaPosicionEntity entidad) {
        if (entidad == null) return null;
        return new EntradaTablaPosicion(
                entidad.getId(),
                entidad.getTorneoId(),
                entidad.getEquipoId(),
                entidad.getNombreEquipo(),
                entidad.getPartidosJugados(),
                entidad.getPartidosGanados(),
                entidad.getPartidosEmpatados(),
                entidad.getPartidosPerdidos(),
                entidad.getGolesAFavor(),
                entidad.getGolesEnContra(),
                entidad.getDiferenciaGoles(),
                entidad.getPuntos()
        );
    }
}
