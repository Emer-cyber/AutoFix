package com.futbolscout.dominio.puerto.entrada;

import com.futbolscout.dominio.modelo.EstadoOrdenTrabajo;
import com.futbolscout.dominio.modelo.OrdenTrabajo;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Caso de uso principal para el ciclo de vida de la Orden de Trabajo (OT).
 */
public interface OrdenTrabajoUseCase {
    OrdenTrabajo abrirOrden(Long vehiculoId, String fallaReportada, LocalDateTime fechaEstimadaEntrega, String observaciones);
    OrdenTrabajo asignarMecanico(Long ordenId, Long mecanicoId, String diagnosticoInicial);
    OrdenTrabajo cambiarEstado(Long ordenId, EstadoOrdenTrabajo nuevoEstado);
    OrdenTrabajo agregarServicio(Long ordenId, String descripcionServicio, BigDecimal costo);
    OrdenTrabajo agregarRepuesto(Long ordenId, Long repuestoId, int cantidad);
    OrdenTrabajo liquidarYFinalizar(Long ordenId, String diagnosticoFinal);
    OrdenTrabajo entregarVehiculo(Long ordenId);
    OrdenTrabajo obtenerPorId(Long id);
    OrdenTrabajo obtenerPorCodigo(String codigoOT);
    List<OrdenTrabajo> consultarHistorialPorPlaca(String placa);
    List<OrdenTrabajo> listarPorMecanico(Long mecanicoId);
    List<OrdenTrabajo> listarPorEstado(EstadoOrdenTrabajo estado);
    List<OrdenTrabajo> listarTodas();
}
