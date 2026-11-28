package com.futbolscout.dominio.modelo;

/**
 * Estados del ciclo de vida de una Solicitud de Cita en AutoFix Pro.
 */
public enum EstadoCita {
    PENDIENTE("Pendiente de evaluación por recepción"),
    CONFIRMADA("Cita confirmada y cupo reservado"),
    RECHAZADA("Solicitud rechazada"),
    ATENDIDA("Vehículo ingresado al taller");

    private final String descripcion;

    EstadoCita(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
