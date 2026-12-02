package com.autofixpro.dominio.puerto.entrada;

import com.autofixpro.dominio.modelo.CategoriaRepuesto;
import com.autofixpro.dominio.modelo.Repuesto;
import java.math.BigDecimal;
import java.util.List;

/**
 * Caso de uso para la gestión del almacén e inventario de repuestos.
 */
public interface RepuestoUseCase {
    void asegurarSaldosApertura();
    List<com.autofixpro.dominio.modelo.MovimientoInventario> listarMovimientos(Long repuestoId);
    Repuesto registrarRepuesto(String codigoOEM, String nombre, CategoriaRepuesto categoria, String marca, Integer stockInicial, Integer stockMinimo, BigDecimal precioVenta, BigDecimal costoCompra, String ubicacion);
    Repuesto ingresarStock(Long id, int cantidad);
    Repuesto descontarStock(Long id, int cantidad);
    Repuesto obtenerPorId(Long id);
    Repuesto obtenerPorCodigoOEM(String codigoOEM);
    List<Repuesto> listarCatalogo();
    List<Repuesto> listarPorCategoria(CategoriaRepuesto categoria);
    List<Repuesto> listarAlertasBajoStock();
    List<Repuesto> buscarPorTermino(String termino);
}
