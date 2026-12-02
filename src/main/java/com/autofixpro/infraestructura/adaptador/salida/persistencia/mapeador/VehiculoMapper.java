package com.autofixpro.infraestructura.adaptador.salida.persistencia.mapeador;

import com.autofixpro.dominio.modelo.Vehiculo;
import com.autofixpro.infraestructura.adaptador.salida.persistencia.entidad.VehiculoEntity;

public class VehiculoMapper {

    public static VehiculoEntity aEntidad(Vehiculo dominio) {
        if (dominio == null) return null;
        return new VehiculoEntity(
                dominio.getId(),
                dominio.getPlaca(),
                dominio.getMarca(),
                dominio.getModelo(),
                dominio.getAnio(),
                dominio.getColor(),
                dominio.getKilometraje(),
                dominio.getNumeroVin(),
                dominio.getClienteId(),
                dominio.getCombustible()
        );
    }

    public static Vehiculo aDominio(VehiculoEntity entidad) {
        if (entidad == null) return null;
        Vehiculo vehiculo = new Vehiculo(
                entidad.getId(),
                entidad.getPlaca(),
                entidad.getMarca(),
                entidad.getModelo(),
                entidad.getAnio(),
                entidad.getColor(),
                entidad.getKilometraje(),
                entidad.getNumeroVin(),
                entidad.getClienteId()
        );
        vehiculo.setCombustible(entidad.getCombustible());
        return vehiculo;
    }
}
