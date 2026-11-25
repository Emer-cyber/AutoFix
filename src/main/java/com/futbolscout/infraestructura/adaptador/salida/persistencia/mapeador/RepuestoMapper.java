package com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador;

import com.futbolscout.dominio.modelo.Repuesto;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.RepuestoEntity;

public class RepuestoMapper {

    public static RepuestoEntity aEntidad(Repuesto dominio) {
        if (dominio == null) return null;
        return new RepuestoEntity(
                dominio.getId(),
                dominio.getCodigoOEM(),
                dominio.getNombre(),
                dominio.getCategoria(),
                dominio.getMarca(),
                dominio.getStock(),
                dominio.getStockMinimo(),
                dominio.getPrecioVenta(),
                dominio.getCostoCompra(),
                dominio.getUbicacionAlmacen()
        );
    }

    public static Repuesto aDominio(RepuestoEntity entidad) {
        if (entidad == null) return null;
        return new Repuesto(
                entidad.getId(),
                entidad.getCodigoOEM(),
                entidad.getNombre(),
                entidad.getCategoria(),
                entidad.getMarca(),
                entidad.getStock(),
                entidad.getStockMinimo(),
                entidad.getPrecioVenta(),
                entidad.getCostoCompra(),
                entidad.getUbicacionAlmacen()
        );
    }
}
