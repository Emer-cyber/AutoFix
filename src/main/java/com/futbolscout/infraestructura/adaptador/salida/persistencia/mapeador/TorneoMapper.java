package com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador;

import com.futbolscout.dominio.modelo.Torneo;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.TorneoEntity;

import java.util.ArrayList;

public class TorneoMapper {

    public static TorneoEntity aEntidad(Torneo dominio) {
        if (dominio == null) return null;
        return new TorneoEntity(
                dominio.getId(),
                dominio.getNombre(),
                dominio.getCategoria(),
                dominio.getFechaInicio(),
                dominio.getFechaFin(),
                dominio.getEstado(),
                new ArrayList<>(dominio.getEquiposIds())
        );
    }

    public static Torneo aDominio(TorneoEntity entidad) {
        if (entidad == null) return null;
        return new Torneo(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getCategoria(),
                entidad.getFechaInicio(),
                entidad.getFechaFin(),
                entidad.getEstado(),
                entidad.getEquiposIds()
        );
    }
}
