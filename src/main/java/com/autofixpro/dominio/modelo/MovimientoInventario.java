package com.autofixpro.dominio.modelo;

import java.time.LocalDateTime;

public record MovimientoInventario(Long id, Long repuestoId, String nombreRepuesto,
        String tipo, int cantidad, int stockAnterior, int stockPosterior,
        Long ordenTrabajoId, String motivo, LocalDateTime fecha, String usuario) {
    public static MovimientoInventario crear(Repuesto repuesto, String tipo, int cantidad,
            int stockAnterior, Long ordenTrabajoId, String motivo) {
        return new MovimientoInventario(null, repuesto.getId(), repuesto.getNombre(), tipo, cantidad,
                stockAnterior, repuesto.getStock(), ordenTrabajoId, motivo, LocalDateTime.now(), null);
    }
}
