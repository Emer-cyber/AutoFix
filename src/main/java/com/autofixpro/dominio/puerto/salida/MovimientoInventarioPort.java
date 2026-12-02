package com.autofixpro.dominio.puerto.salida;

import com.autofixpro.dominio.modelo.MovimientoInventario;
import java.util.List;

public interface MovimientoInventarioPort {
    MovimientoInventario registrar(MovimientoInventario movimiento);
    List<MovimientoInventario> listarPorRepuesto(Long repuestoId);
}
