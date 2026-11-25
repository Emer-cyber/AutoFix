package com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador;

import com.futbolscout.dominio.modelo.EntradaListaSeguimiento;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.ListaSeguimientoEntity;

public class ListaSeguimientoMapper {

    public static ListaSeguimientoEntity aEntidad(EntradaListaSeguimiento dominio) {
        if (dominio == null) return null;
        return new ListaSeguimientoEntity(
                dominio.getId(),
                dominio.getVisorId(),
                dominio.getJugadorId(),
                dominio.getCalificacionRendimiento(),
                dominio.getNotasScout(),
                dominio.getFechaRegistro()
        );
    }

    public static EntradaListaSeguimiento aDominio(ListaSeguimientoEntity entidad) {
        if (entidad == null) return null;
        return new EntradaListaSeguimiento(
                entidad.getId(),
                entidad.getVisorId(),
                entidad.getJugadorId(),
                entidad.getCalificacionRendimiento(),
                entidad.getNotasScout(),
                entidad.getFechaRegistro()
        );
    }
}
