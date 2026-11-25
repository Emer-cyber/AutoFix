package com.futbolscout.dominio.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo de dominio puro para la Orden de Trabajo (OT) automotriz.
 */
public class OrdenTrabajo {
    private Long id;
    private String codigoOT;
    private Long vehiculoId;
    private String placaVehiculo;
    private Long clienteId;
    private String nombreCliente;
    private Long mecanicoId;
    private String nombreMecanico;
    private LocalDateTime fechaIngreso;
    private LocalDateTime fechaEstimadaEntrega;
    private LocalDateTime fechaSalida;
    private EstadoOrdenTrabajo estado;
    private String fallaReportada;
    private String diagnosticoTecnico;
    private String observaciones;
    private BigDecimal costoManoObra;
    private BigDecimal totalRepuestos;
    private BigDecimal costoTotal;
    private List<DetalleServicioOT> servicios;
    private List<DetalleRepuestoOT> repuestosUsados;

    public OrdenTrabajo() {
        this.fechaIngreso = LocalDateTime.now();
        this.estado = EstadoOrdenTrabajo.RECEPCION;
        this.costoManoObra = BigDecimal.ZERO;
        this.totalRepuestos = BigDecimal.ZERO;
        this.costoTotal = BigDecimal.ZERO;
        this.servicios = new ArrayList<>();
        this.repuestosUsados = new ArrayList<>();
    }

    public OrdenTrabajo(Long id, String codigoOT, Long vehiculoId, String placaVehiculo, Long clienteId, String nombreCliente,
                        Long mecanicoId, String nombreMecanico, LocalDateTime fechaIngreso, LocalDateTime fechaEstimadaEntrega,
                        EstadoOrdenTrabajo estado, String fallaReportada, String diagnosticoTecnico, String observaciones) {
        this.id = id;
        this.codigoOT = codigoOT;
        this.vehiculoId = vehiculoId;
        this.placaVehiculo = placaVehiculo;
        this.clienteId = clienteId;
        this.nombreCliente = nombreCliente;
        this.mecanicoId = mecanicoId;
        this.nombreMecanico = nombreMecanico;
        this.fechaIngreso = (fechaIngreso != null) ? fechaIngreso : LocalDateTime.now();
        this.fechaEstimadaEntrega = fechaEstimadaEntrega;
        this.estado = (estado != null) ? estado : EstadoOrdenTrabajo.RECEPCION;
        this.fallaReportada = fallaReportada;
        this.diagnosticoTecnico = diagnosticoTecnico;
        this.observaciones = observaciones;
        this.costoManoObra = BigDecimal.ZERO;
        this.totalRepuestos = BigDecimal.ZERO;
        this.costoTotal = BigDecimal.ZERO;
        this.servicios = new ArrayList<>();
        this.repuestosUsados = new ArrayList<>();
    }

    public void recalcularTotales() {
        BigDecimal sumServicios = BigDecimal.ZERO;
        if (servicios != null) {
            for (DetalleServicioOT s : servicios) {
                if (s.getCosto() != null) {
                    sumServicios = sumServicios.add(s.getCosto());
                }
            }
        }
        this.costoManoObra = sumServicios;

        BigDecimal sumRepuestos = BigDecimal.ZERO;
        if (repuestosUsados != null) {
            for (DetalleRepuestoOT r : repuestosUsados) {
                if (r.getSubtotal() != null) {
                    sumRepuestos = sumRepuestos.add(r.getSubtotal());
                }
            }
        }
        this.totalRepuestos = sumRepuestos;

        this.costoTotal = this.costoManoObra.add(this.totalRepuestos);
    }

    public void agregarServicio(DetalleServicioOT servicio) {
        if (this.servicios == null) {
            this.servicios = new ArrayList<>();
        }
        this.servicios.add(servicio);
        recalcularTotales();
    }

    public void agregarRepuesto(DetalleRepuestoOT repuesto) {
        if (this.repuestosUsados == null) {
            this.repuestosUsados = new ArrayList<>();
        }
        this.repuestosUsados.add(repuesto);
        recalcularTotales();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigoOT() {
        return codigoOT;
    }

    public void setCodigoOT(String codigoOT) {
        this.codigoOT = codigoOT;
    }

    public Long getVehiculoId() {
        return vehiculoId;
    }

    public void setVehiculoId(Long vehiculoId) {
        this.vehiculoId = vehiculoId;
    }

    public String getPlacaVehiculo() {
        return placaVehiculo;
    }

    public void setPlacaVehiculo(String placaVehiculo) {
        this.placaVehiculo = placaVehiculo;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public Long getMecanicoId() {
        return mecanicoId;
    }

    public void setMecanicoId(Long mecanicoId) {
        this.mecanicoId = mecanicoId;
    }

    public String getNombreMecanico() {
        return nombreMecanico;
    }

    public void setNombreMecanico(String nombreMecanico) {
        this.nombreMecanico = nombreMecanico;
    }

    public LocalDateTime getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDateTime fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public LocalDateTime getFechaEstimadaEntrega() {
        return fechaEstimadaEntrega;
    }

    public void setFechaEstimadaEntrega(LocalDateTime fechaEstimadaEntrega) {
        this.fechaEstimadaEntrega = fechaEstimadaEntrega;
    }

    public LocalDateTime getFechaSalida() {
        return fechaSalida;
    }

    public void setFechaSalida(LocalDateTime fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public EstadoOrdenTrabajo getEstado() {
        return estado;
    }

    public void setEstado(EstadoOrdenTrabajo estado) {
        this.estado = estado;
    }

    public String getFallaReportada() {
        return fallaReportada;
    }

    public void setFallaReportada(String fallaReportada) {
        this.fallaReportada = fallaReportada;
    }

    public String getDiagnosticoTecnico() {
        return diagnosticoTecnico;
    }

    public void setDiagnosticoTecnico(String diagnosticoTecnico) {
        this.diagnosticoTecnico = diagnosticoTecnico;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public BigDecimal getCostoManoObra() {
        return costoManoObra;
    }

    public void setCostoManoObra(BigDecimal costoManoObra) {
        this.costoManoObra = costoManoObra;
    }

    public BigDecimal getTotalRepuestos() {
        return totalRepuestos;
    }

    public void setTotalRepuestos(BigDecimal totalRepuestos) {
        this.totalRepuestos = totalRepuestos;
    }

    public BigDecimal getCostoTotal() {
        return costoTotal;
    }

    public void setCostoTotal(BigDecimal costoTotal) {
        this.costoTotal = costoTotal;
    }

    public List<DetalleServicioOT> getServicios() {
        return servicios;
    }

    public void setServicios(List<DetalleServicioOT> servicios) {
        this.servicios = servicios;
        recalcularTotales();
    }

    public List<DetalleRepuestoOT> getRepuestosUsados() {
        return repuestosUsados;
    }

    public void setRepuestosUsados(List<DetalleRepuestoOT> repuestosUsados) {
        this.repuestosUsados = repuestosUsados;
        recalcularTotales();
    }
}
