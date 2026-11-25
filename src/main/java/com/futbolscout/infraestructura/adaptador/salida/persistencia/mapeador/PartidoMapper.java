package com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador;

import com.futbolscout.dominio.modelo.Partido;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.PartidoEntity;

public class PartidoMapper {

    public static PartidoEntity aEntidad(Partido dominio) {
        if (dominio == null) return null;
        return new PartidoEntity(
                dominio.getId(),
                dominio.getTorneoId(),
                dominio.getJornada(),
                dominio.getEquipoLocalId(),
                dominio.getEquipoVisitanteId(),
                dominio.getGolesLocal(),
                dominio.getGolesVisitante(),
                dominio.getEstado(),
                dominio.getFechaHora()
        );
    }

    public static Partido aDominio(PartidoEntity entidad) {
        if (entidad == null) return null;
        return new Partido(
                entidad.getId(),
                entidad.getTorneoId(),
                entidad.getJornada(),
                entidad.getEquipoLocalId(),
                entidad.getEquipoVisitanteId(),
                entidad.getGolesLocal(),
                entidad.getGolesVisitante(),
                entidad.getEstado(),
                entidad.getFechaHora()
        );
    }
}
