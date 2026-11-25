package com.futbolscout.dominio.modelo;

import java.math.BigDecimal;

/**
 * Detalle de Mano de Obra o Servicio aplicado a una Orden de Trabajo.
 */
public class DetalleServicioOT {
    private Long id;
    private Long ordenTrabajoId;
    private String descripcion;
    private BigDecimal costo;

    public DetalleServicioOT() {
        this.costo = BigDecimal.ZERO;
    }

    public DetalleServicioOT(Long id, Long ordenTrabajoId, String descripcion, BigDecimal costo) {
        this.id = id;
        this.ordenTrabajoId = ordenTrabajoId;
        this.descripcion = descripcion;
        this.costo = costo != null ? costo : BigDecimal.ZERO;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrdenTrabajoId() {
        return ordenTrabajoId;
    }

    public void setOrdenTrabajoId(Long ordenTrabajoId) {
        this.ordenTrabajoId = ordenTrabajoId;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getCosto() {
        return costo;
    }

    public void setCosto(BigDecimal costo) {
        this.costo = costo;
    }
}
