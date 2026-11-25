package com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador;

import com.futbolscout.dominio.modelo.Vehiculo;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.VehiculoEntity;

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
                dominio.getClienteId()
        );
    }

    public static Vehiculo aDominio(VehiculoEntity entidad) {
        if (entidad == null) return null;
        return new Vehiculo(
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
    }
}
