package com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador;

import com.futbolscout.dominio.modelo.DetalleRepuestoOT;
import com.futbolscout.dominio.modelo.DetalleServicioOT;
import com.futbolscout.dominio.modelo.OrdenTrabajo;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.DetalleRepuestoEntity;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.DetalleServicioEntity;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.OrdenTrabajoEntity;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class OrdenTrabajoMapper {

    public static OrdenTrabajoEntity aEntidad(OrdenTrabajo dominio) {
        if (dominio == null) return null;
        return new OrdenTrabajoEntity(
                dominio.getId(),
                dominio.getCodigoOT(),
                dominio.getVehiculoId(),
                dominio.getPlacaVehiculo(),
                dominio.getClienteId(),
                dominio.getNombreCliente(),
                dominio.getMecanicoId(),
                dominio.getNombreMecanico(),
                dominio.getFechaIngreso(),
                dominio.getFechaEstimadaEntrega(),
                dominio.getFechaSalida(),
                dominio.getEstado(),
                dominio.getFallaReportada(),
                dominio.getDiagnosticoTecnico(),
                dominio.getObservaciones(),
                dominio.getCostoManoObra(),
                dominio.getTotalRepuestos(),
                dominio.getCostoTotal()
        );
    }

    public static OrdenTrabajo aDominio(OrdenTrabajoEntity entidad) {
        if (entidad == null) return null;
        OrdenTrabajo dominio = new OrdenTrabajo(
                entidad.getId(),
                entidad.getCodigoOT(),
                entidad.getVehiculoId(),
                entidad.getPlacaVehiculo(),
                entidad.getClienteId(),
                entidad.getNombreCliente(),
                entidad.getMecanicoId(),
                entidad.getNombreMecanico(),
                entidad.getFechaIngreso(),
                entidad.getFechaEstimadaEntrega(),
                entidad.getEstado(),
                entidad.getFallaReportada(),
                entidad.getDiagnosticoTecnico(),
                entidad.getObservaciones()
        );
        dominio.setFechaSalida(entidad.getFechaSalida());
        dominio.setCostoManoObra(entidad.getCostoManoObra());
        dominio.setTotalRepuestos(entidad.getTotalRepuestos());
        dominio.setCostoTotal(entidad.getCostoTotal());
        return dominio;
    }

    public static OrdenTrabajo aDominioCompleto(OrdenTrabajoEntity entidad,
                                                List<DetalleServicioEntity> serviciosEnt,
                                                List<DetalleRepuestoEntity> repuestosEnt) {
        if (entidad == null) return null;
        OrdenTrabajo dominio = aDominio(entidad);

        if (serviciosEnt != null) {
            dominio.setServicios(serviciosEnt.stream()
                    .map(OrdenTrabajoMapper::servicioADominio)
                    .collect(Collectors.toList()));
        } else {
            dominio.setServicios(Collections.emptyList());
        }

        if (repuestosEnt != null) {
            dominio.setRepuestosUsados(repuestosEnt.stream()
                    .map(OrdenTrabajoMapper::repuestoADominio)
                    .collect(Collectors.toList()));
        } else {
            dominio.setRepuestosUsados(Collections.emptyList());
        }

        return dominio;
    }

    public static DetalleServicioEntity servicioAEntidad(DetalleServicioOT dominio) {
        if (dominio == null) return null;
        return new DetalleServicioEntity(
                dominio.getId(),
                dominio.getOrdenTrabajoId(),
                dominio.getDescripcion(),
                dominio.getCosto()
        );
    }

    public static DetalleServicioOT servicioADominio(DetalleServicioEntity entidad) {
        if (entidad == null) return null;
        return new DetalleServicioOT(
                entidad.getId(),
                entidad.getOrdenTrabajoId(),
                entidad.getDescripcion(),
                entidad.getCosto()
        );
    }

    public static DetalleRepuestoEntity repuestoAEntidad(DetalleRepuestoOT dominio) {
        if (dominio == null) return null;
        return new DetalleRepuestoEntity(
                dominio.getId(),
                dominio.getOrdenTrabajoId(),
                dominio.getRepuestoId(),
                dominio.getNombreRepuesto(),
                dominio.getCantidad(),
                dominio.getPrecioUnitario(),
                dominio.getSubtotal()
        );
    }

    public static DetalleRepuestoOT repuestoADominio(DetalleRepuestoEntity entidad) {
        if (entidad == null) return null;
        DetalleRepuestoOT dominio = new DetalleRepuestoOT(
                entidad.getId(),
                entidad.getOrdenTrabajoId(),
                entidad.getRepuestoId(),
                entidad.getNombreRepuesto(),
                entidad.getCantidad(),
                entidad.getPrecioUnitario()
        );
        dominio.setSubtotal(entidad.getSubtotal());
        return dominio;
    }
}
