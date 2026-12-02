package com.autofixpro.aplicacion.servicio;

import com.autofixpro.dominio.excepcion.RecursoNoEncontradoExcepcion;
import com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion;
import com.autofixpro.dominio.modelo.CategoriaRepuesto;
import com.autofixpro.dominio.modelo.Repuesto;
import com.autofixpro.dominio.modelo.MovimientoInventario;
import com.autofixpro.dominio.puerto.salida.MovimientoInventarioPort;
import com.autofixpro.dominio.puerto.entrada.RepuestoUseCase;
import com.autofixpro.dominio.puerto.salida.RepuestoRepositoryPort;

import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio de aplicación para la gestión de repuestos, inventario y control de stock.
 */
public class RepuestoService implements RepuestoUseCase {

    private final RepuestoRepositoryPort repuestoRepository;

    private final MovimientoInventarioPort movimientos;

    public RepuestoService(RepuestoRepositoryPort repuestoRepository, MovimientoInventarioPort movimientos) {
        this.repuestoRepository = repuestoRepository;
        this.movimientos = movimientos;
    }

    @Override
    public void asegurarSaldosApertura() {
        for (Repuesto repuesto : repuestoRepository.listarTodos()) {
            if (movimientos.listarPorRepuesto(repuesto.getId()).isEmpty())
                movimientos.registrar(MovimientoInventario.crear(repuesto, "APERTURA", repuesto.getStock(), 0, null,
                        "Saldo de apertura al activar la auditoría de inventario"));
        }
    }

    @Override
    public List<MovimientoInventario> listarMovimientos(Long repuestoId) {
        obtenerPorId(repuestoId);
        return movimientos.listarPorRepuesto(repuestoId);
    }

    @Override
    public Repuesto registrarRepuesto(String codigoOEM, String nombre, CategoriaRepuesto categoria, String marca,
                                      Integer stockInicial, Integer stockMinimo, BigDecimal precioVenta, BigDecimal costoCompra, String ubicacion) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("El nombre del repuesto es obligatorio");
        }
        if (categoria == null) {
            throw new ReglaNegocioExcepcion("La categoría del repuesto es obligatoria");
        }
        if (precioVenta == null || precioVenta.compareTo(BigDecimal.ZERO) < 0) {
            throw new ReglaNegocioExcepcion("El precio de venta no puede ser negativo");
        }

        String oemLimpio = (codigoOEM != null && !codigoOEM.trim().isEmpty()) ? codigoOEM.trim().toUpperCase() : null;
        if (oemLimpio != null && repuestoRepository.buscarPorCodigoOEM(oemLimpio).isPresent()) {
            throw new ReglaNegocioExcepcion("Ya existe un repuesto registrado con el código OEM: " + oemLimpio);
        }

        if (stockInicial != null && stockInicial < 0 || stockMinimo != null && stockMinimo < 0 || costoCompra != null && costoCompra.signum() < 0)
            throw new ReglaNegocioExcepcion("Stock, mínimo y costo de compra deben ser no negativos");
        int stock = (stockInicial != null && stockInicial >= 0) ? stockInicial : 0;
        int min = (stockMinimo != null && stockMinimo >= 0) ? stockMinimo : 5;
        BigDecimal costo = (costoCompra != null && costoCompra.compareTo(BigDecimal.ZERO) >= 0) ? costoCompra : BigDecimal.ZERO;

        Repuesto repuesto = new Repuesto(null, oemLimpio, nombre.trim(), categoria, marca, stock, min, precioVenta, costo, ubicacion);
        Repuesto guardado = repuestoRepository.guardar(repuesto);
        movimientos.registrar(MovimientoInventario.crear(guardado, "INICIAL", guardado.getStock(), 0, null, "Registro de stock inicial"));
        return guardado;
    }

    @Override
    public Repuesto ingresarStock(Long id, int cantidad) {
        if (cantidad <= 0) {
            throw new ReglaNegocioExcepcion("La cantidad a ingresar al stock debe ser mayor a cero");
        }
        Repuesto repuesto = obtenerPorId(id);
        int anterior = repuesto.getStock();
        repuesto.aumentarStock(cantidad);
        Repuesto guardado = repuestoRepository.guardar(repuesto);
        movimientos.registrar(MovimientoInventario.crear(guardado, "INGRESO", cantidad, anterior, null, "Reabastecimiento de almacén"));
        return guardado;
    }

    @Override
    public Repuesto descontarStock(Long id, int cantidad) {
        if (cantidad <= 0) {
            throw new ReglaNegocioExcepcion("La cantidad a descontar del stock debe ser mayor a cero");
        }
        Repuesto repuesto = obtenerPorId(id);
        int anterior = repuesto.getStock();
        try {
            repuesto.descontarStock(cantidad);
        } catch (IllegalStateException e) {
            throw new ReglaNegocioExcepcion(e.getMessage());
        }
        Repuesto guardado = repuestoRepository.guardar(repuesto);
        movimientos.registrar(MovimientoInventario.crear(guardado, "SALIDA", -cantidad, anterior, null, "Salida directa de almacén"));
        return guardado;
    }

    @Override
    public Repuesto obtenerPorId(Long id) {
        return repuestoRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Repuesto no encontrado con ID: " + id));
    }

    @Override
    public Repuesto obtenerPorCodigoOEM(String codigoOEM) {
        if (codigoOEM == null || codigoOEM.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("El código OEM no puede estar vacío");
        }
        return repuestoRepository.buscarPorCodigoOEM(codigoOEM.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Repuesto no encontrado con código OEM: " + codigoOEM.trim().toUpperCase()));
    }

    @Override
    public List<Repuesto> listarCatalogo() {
        return repuestoRepository.listarTodos();
    }

    @Override
    public List<Repuesto> listarPorCategoria(CategoriaRepuesto categoria) {
        return repuestoRepository.listarPorCategoria(categoria);
    }

    @Override
    public List<Repuesto> listarAlertasBajoStock() {
        return repuestoRepository.listarBajoStock();
    }

    @Override
    public List<Repuesto> buscarPorTermino(String termino) {
        if (termino == null || termino.trim().isEmpty()) {
            return repuestoRepository.listarTodos();
        }
        return repuestoRepository.buscarPorNombre(termino.trim());
    }
}
