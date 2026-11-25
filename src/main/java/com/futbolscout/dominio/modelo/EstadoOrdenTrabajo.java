package com.futbolscout.dominio.modelo;

/**
 * Estados del ciclo de vida de una Orden de Trabajo (OT) en AutoFix Pro.
 */
public enum EstadoOrdenTrabajo {
    RECEPCION("Recepción del vehículo en taller"),
    DIAGNOSTICO("En evaluación técnica y diagnóstico"),
    EN_REPARACION("En proceso de reparación / mantenimiento"),
    PRUEBA_RUTA("En control de calidad y prueba de ruta"),
    FINALIZADO("Trabajo terminado - Pendiente de pago/entrega"),
    ENTREGADO("Vehículo entregado al cliente"),
    CANCELADO("Orden de trabajo cancelada");

    private final String descripcion;

    EstadoOrdenTrabajo(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean isTerminal() {
        return this == ENTREGADO || this == CANCELADO;
    }
}
