package com.autofixpro.aplicacion.servicio;

import com.autofixpro.dominio.excepcion.RecursoNoEncontradoExcepcion;
import com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion;
import com.autofixpro.dominio.modelo.*;
import com.autofixpro.dominio.puerto.entrada.OrdenTrabajoUseCase;
import com.autofixpro.dominio.puerto.salida.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.util.List;


/**
 * Servicio de aplicación central para el flujo de Órdenes de Trabajo (OT),
 * asignación de técnicos mecánicos, liquidación y consumo de repuestos.
 */
public class OrdenTrabajoService implements OrdenTrabajoUseCase {

    private final OrdenTrabajoRepositoryPort ordenTrabajoRepository;
    private final VehiculoRepositoryPort vehiculoRepository;
    private final ClienteRepositoryPort clienteRepository;
    private final MecanicoRepositoryPort mecanicoRepository;
    private final RepuestoRepositoryPort repuestoRepository;

    private final GeneradorCodigoPort generadorCodigo;
    private final MovimientoInventarioPort movimientos;

    public OrdenTrabajoService(OrdenTrabajoRepositoryPort ordenTrabajoRepository,
                               VehiculoRepositoryPort vehiculoRepository,
                               ClienteRepositoryPort clienteRepository,
                               MecanicoRepositoryPort mecanicoRepository,
                               RepuestoRepositoryPort repuestoRepository,
                               GeneradorCodigoPort generadorCodigo, MovimientoInventarioPort movimientos) {
        this.ordenTrabajoRepository = ordenTrabajoRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.clienteRepository = clienteRepository;
        this.mecanicoRepository = mecanicoRepository;
        this.repuestoRepository = repuestoRepository;
        this.generadorCodigo = generadorCodigo;
        this.movimientos = movimientos;
    }

    @Override
    public OrdenTrabajo abrirOrden(Long vehiculoId, String fallaReportada, LocalDateTime fechaEstimadaEntrega, String observaciones) {
        if (vehiculoId == null) {
            throw new ReglaNegocioExcepcion("El ID del vehículo es obligatorio para abrir una Orden de Trabajo");
        }
        if (fallaReportada == null || fallaReportada.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("Debe especificarse el motivo o falla reportada por el cliente");
        }

        Vehiculo vehiculo = vehiculoRepository.buscarPorId(vehiculoId)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Vehículo no encontrado con ID: " + vehiculoId));

        // Validar que el vehículo no tenga una OT activa en curso
        List<OrdenTrabajo> otsVehiculo = ordenTrabajoRepository.listarPorVehiculo(vehiculoId);
        boolean tieneActiva = otsVehiculo.stream().anyMatch(ot -> !ot.getEstado().isTerminal());
        if (tieneActiva) {
            throw new ReglaNegocioExcepcion("El vehículo con placa " + vehiculo.getPlaca() + " ya cuenta con una Orden de Trabajo activa en taller.");
        }

        Cliente cliente = clienteRepository.buscarPorId(vehiculo.getClienteId())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Cliente propietario no encontrado con ID: " + vehiculo.getClienteId()));

        String codigoOT = generadorCodigo.generar("OT");
        OrdenTrabajo nuevaOT = new OrdenTrabajo(
                null,
                codigoOT,
                vehiculo.getId(),
                vehiculo.getPlaca(),
                cliente.getId(),
                cliente.getNombreCompleto(),
                null,
                null,
                LocalDateTime.now(),
                fechaEstimadaEntrega,
                EstadoOrdenTrabajo.RECEPCION,
                fallaReportada.trim(),
                null,
                observaciones
        );

        return ordenTrabajoRepository.guardar(nuevaOT);
    }

    @Override
    public OrdenTrabajo asignarMecanico(Long ordenId, Long mecanicoId, String diagnosticoInicial) {
        OrdenTrabajo orden = obtenerPorId(ordenId);
        if (orden.getEstado().isTerminal() || orden.getEstado() == EstadoOrdenTrabajo.FINALIZADO) {
            throw new ReglaNegocioExcepcion("No se puede asignar mecánico a una Orden de Trabajo en estado finalizado o cancelado (" + orden.getEstado() + ")");
        }

        Mecanico mecanico = mecanicoRepository.buscarPorId(mecanicoId)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Mecánico no encontrado con ID: " + mecanicoId));

        if (!mecanico.isActivo()) {
            throw new ReglaNegocioExcepcion("El mecánico " + mecanico.getNombreCompleto() + " no está disponible / inactivo");
        }

        orden.setMecanicoId(mecanico.getId());
        orden.setNombreMecanico(mecanico.getNombreCompleto() + " (" + mecanico.getEspecialidad().name() + ")");

        if (diagnosticoInicial != null && !diagnosticoInicial.trim().isEmpty()) {
            orden.setDiagnosticoTecnico(diagnosticoInicial.trim());
        }

        if (orden.getEstado() == EstadoOrdenTrabajo.RECEPCION) {
            orden.setEstado(EstadoOrdenTrabajo.DIAGNOSTICO);
        }

        return ordenTrabajoRepository.guardar(orden);
    }

    @Override
    public OrdenTrabajo cambiarEstado(Long ordenId, EstadoOrdenTrabajo nuevoEstado) {
        if (nuevoEstado == null) {
            throw new ReglaNegocioExcepcion("El nuevo estado de la orden es obligatorio");
        }
        OrdenTrabajo orden = obtenerPorId(ordenId);
        if (orden.getEstado().isTerminal() || orden.getEstado() == EstadoOrdenTrabajo.FINALIZADO) {
            throw new ReglaNegocioExcepcion("La Orden de Trabajo ya se encuentra cerrada (" + orden.getEstado() + ")");
        }

        EstadoOrdenTrabajo actual = orden.getEstado();
        boolean permitido = switch (actual) {
            case RECEPCION -> nuevoEstado == EstadoOrdenTrabajo.DIAGNOSTICO || nuevoEstado == EstadoOrdenTrabajo.CANCELADO;
            case DIAGNOSTICO -> nuevoEstado == EstadoOrdenTrabajo.EN_REPARACION || nuevoEstado == EstadoOrdenTrabajo.CANCELADO;
            case EN_REPARACION -> nuevoEstado == EstadoOrdenTrabajo.PRUEBA_RUTA;
            case PRUEBA_RUTA -> nuevoEstado == EstadoOrdenTrabajo.EN_REPARACION;
            default -> false;
        };
        if (!permitido) throw new ReglaNegocioExcepcion("Transición no permitida: " + actual + " → " + nuevoEstado + ". Use finalizar o entregar para cerrar la orden.");
        if (nuevoEstado == EstadoOrdenTrabajo.EN_REPARACION && orden.getMecanicoId() == null)
            throw new ReglaNegocioExcepcion("Debe asignar un técnico antes de iniciar la reparación");
        orden.setEstado(nuevoEstado);

        return ordenTrabajoRepository.guardar(orden);
    }

    @Override
    public OrdenTrabajo agregarServicio(Long ordenId, String descripcionServicio, BigDecimal costo) {
        if (descripcionServicio == null || descripcionServicio.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("La descripción del servicio de mano de obra es obligatoria");
        }
        if (costo == null || costo.compareTo(BigDecimal.ZERO) < 0) {
            throw new ReglaNegocioExcepcion("El costo de la mano de obra no puede ser negativo");
        }

        OrdenTrabajo orden = obtenerPorId(ordenId);
        if (orden.getEstado().isTerminal() || orden.getEstado() == EstadoOrdenTrabajo.FINALIZADO) {
            throw new ReglaNegocioExcepcion("No se pueden agregar servicios a una orden finalizada o cancelada");
        }
        exigirTecnicoAsignado(orden);

        DetalleServicioOT servicio = new DetalleServicioOT(null, ordenId, descripcionServicio.trim(), costo);
        orden.agregarServicio(servicio);

        if (orden.getEstado() == EstadoOrdenTrabajo.RECEPCION || orden.getEstado() == EstadoOrdenTrabajo.DIAGNOSTICO) {
            orden.setEstado(EstadoOrdenTrabajo.EN_REPARACION);
        }

        return ordenTrabajoRepository.guardar(orden);
    }

    @Override
    public OrdenTrabajo agregarRepuesto(Long ordenId, Long repuestoId, int cantidad) {
        if (cantidad <= 0) {
            throw new ReglaNegocioExcepcion("La cantidad de repuestos debe ser mayor a cero");
        }

        OrdenTrabajo orden = obtenerPorId(ordenId);
        if (orden.getEstado().isTerminal() || orden.getEstado() == EstadoOrdenTrabajo.FINALIZADO) {
            throw new ReglaNegocioExcepcion("No se pueden agregar repuestos a una orden finalizada o cancelada");
        }
        exigirTecnicoAsignado(orden);

        Repuesto repuesto = repuestoRepository.buscarPorId(repuestoId)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Repuesto no encontrado con ID: " + repuestoId));

        if (repuesto.getStock() < cantidad) {
            throw new ReglaNegocioExcepcion("Stock insuficiente para el repuesto '" + repuesto.getNombre() + "'. Stock actual: " + repuesto.getStock() + ", Requerido: " + cantidad);
        }

        // Descontar automáticamente del almacén
        int stockAnterior = repuesto.getStock();
        repuesto.descontarStock(cantidad);
        repuestoRepository.guardar(repuesto);
        movimientos.registrar(MovimientoInventario.crear(repuesto, "CONSUMO_OT", -cantidad, stockAnterior, ordenId, "Consumo en " + orden.getCodigoOT()));

        DetalleRepuestoOT detalle = new DetalleRepuestoOT(null, ordenId, repuesto.getId(), repuesto.getNombre(), cantidad, repuesto.getPrecioVenta());
        orden.agregarRepuesto(detalle);

        if (orden.getEstado() == EstadoOrdenTrabajo.RECEPCION || orden.getEstado() == EstadoOrdenTrabajo.DIAGNOSTICO) {
            orden.setEstado(EstadoOrdenTrabajo.EN_REPARACION);
        }

        return ordenTrabajoRepository.guardar(orden);
    }

    private void exigirTecnicoAsignado(OrdenTrabajo orden) {
        if (orden.getMecanicoId() == null) {
            throw new ReglaNegocioExcepcion("Debe asignar un técnico antes de agregar servicios o repuestos");
        }
    }

    @Override
    public OrdenTrabajo liquidarYFinalizar(Long ordenId, String diagnosticoFinal) {
        OrdenTrabajo orden = obtenerPorId(ordenId);
        if (orden.getEstado() == EstadoOrdenTrabajo.FINALIZADO || orden.getEstado() == EstadoOrdenTrabajo.ENTREGADO) {
            return orden;
        }
        if (orden.getEstado() == EstadoOrdenTrabajo.CANCELADO) {
            throw new ReglaNegocioExcepcion("No se puede liquidar una orden cancelada");
        }

        if (diagnosticoFinal != null && !diagnosticoFinal.trim().isEmpty()) {
            orden.setDiagnosticoTecnico(diagnosticoFinal.trim());
        }

        if (orden.getMecanicoId() == null || orden.getServicios().isEmpty())
            throw new ReglaNegocioExcepcion("La orden necesita un técnico y al menos un servicio antes de finalizar");
        orden.recalcularTotales();
        orden.setEstado(EstadoOrdenTrabajo.FINALIZADO);

        return ordenTrabajoRepository.guardar(orden);
    }

    @Override
    public OrdenTrabajo entregarVehiculo(Long ordenId) {
        OrdenTrabajo orden = obtenerPorId(ordenId);
        if (orden.getEstado() == EstadoOrdenTrabajo.ENTREGADO) return orden;
        if (orden.getEstado() != EstadoOrdenTrabajo.FINALIZADO)
            throw new ReglaNegocioExcepcion("Primero debe finalizar y liquidar la orden antes de entregar el vehículo");

        orden.setEstado(EstadoOrdenTrabajo.ENTREGADO);
        orden.setFechaSalida(LocalDateTime.now());

        return ordenTrabajoRepository.guardar(orden);
    }

    @Override
    public OrdenTrabajo obtenerPorId(Long id) {
        return ordenTrabajoRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Orden de Trabajo no encontrada con ID: " + id));
    }

    @Override
    public OrdenTrabajo obtenerPorCodigo(String codigoOT) {
        if (codigoOT == null || codigoOT.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("El código de OT no puede estar vacío");
        }
        return ordenTrabajoRepository.buscarPorCodigoOT(codigoOT.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Orden de Trabajo no encontrada con código: " + codigoOT));
    }

    @Override
    public List<OrdenTrabajo> consultarHistorialPorPlaca(String placa) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("La placa no puede estar vacía");
        }
        return ordenTrabajoRepository.listarPorPlaca(placa.trim().toUpperCase());
    }

    @Override
    public List<OrdenTrabajo> listarPorMecanico(Long mecanicoId) {
        return ordenTrabajoRepository.listarPorMecanico(mecanicoId);
    }

    @Override
    public List<OrdenTrabajo> listarPorEstado(EstadoOrdenTrabajo estado) {
        return ordenTrabajoRepository.listarPorEstado(estado);
    }

    @Override
    public List<OrdenTrabajo> listarTodas() {
        return ordenTrabajoRepository.listarTodas();
    }
}
