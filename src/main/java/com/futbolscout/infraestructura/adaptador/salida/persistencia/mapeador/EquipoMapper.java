package com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador;

import com.futbolscout.dominio.modelo.Equipo;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.EquipoEntity;

public class EquipoMapper {

    public static EquipoEntity aEntidad(Equipo dominio) {
        if (dominio == null) return null;
        return new EquipoEntity(
                dominio.getId(),
                dominio.getNombre(),
                dominio.getCiudad(),
                dominio.getCategoria(),
                dominio.getEscudoUrl()
        );
    }

    public static Equipo aDominio(EquipoEntity entidad) {
        if (entidad == null) return null;
        return new Equipo(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getCiudad(),
                entidad.getCategoria(),
                entidad.getEscudoUrl()
        );
    }
}
