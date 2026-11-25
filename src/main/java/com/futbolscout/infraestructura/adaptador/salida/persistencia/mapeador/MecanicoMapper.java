package com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador;

import com.futbolscout.dominio.modelo.Mecanico;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.MecanicoEntity;

public class MecanicoMapper {

    public static MecanicoEntity aEntidad(Mecanico dominio) {
        if (dominio == null) return null;
        return new MecanicoEntity(
                dominio.getId(),
                dominio.getUsuarioId(),
                dominio.getNombre(),
                dominio.getApellido(),
                dominio.getEspecialidad(),
                dominio.getTelefono(),
                dominio.getEmail(),
                dominio.isActivo()
        );
    }

    public static Mecanico aDominio(MecanicoEntity entidad) {
        if (entidad == null) return null;
        return new Mecanico(
                entidad.getId(),
                entidad.getUsuarioId(),
                entidad.getNombre(),
                entidad.getApellido(),
                entidad.getEspecialidad(),
                entidad.getTelefono(),
                entidad.getEmail(),
                entidad.isActivo()
        );
    }
}
