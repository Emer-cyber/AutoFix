package com.futbolscout.dominio.puerto.salida;

import com.futbolscout.dominio.modelo.EstadoOrdenTrabajo;
import com.futbolscout.dominio.modelo.OrdenTrabajo;
import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida para la persistencia de Órdenes de Trabajo.
 */
public interface OrdenTrabajoRepositoryPort {
    OrdenTrabajo guardar(OrdenTrabajo ordenTrabajo);
    Optional<OrdenTrabajo> buscarPorId(Long id);
    Optional<OrdenTrabajo> buscarPorCodigoOT(String codigoOT);
    List<OrdenTrabajo> listarPorVehiculo(Long vehiculoId);
    List<OrdenTrabajo> listarPorPlaca(String placa);
    List<OrdenTrabajo> listarPorMecanico(Long mecanicoId);
    List<OrdenTrabajo> listarPorEstado(EstadoOrdenTrabajo estado);
    List<OrdenTrabajo> listarTodas();
    long contarPorEstado(EstadoOrdenTrabajo estado);
    void eliminar(Long id);
}
