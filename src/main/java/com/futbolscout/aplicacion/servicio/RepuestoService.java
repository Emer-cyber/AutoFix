package com.futbolscout.aplicacion.servicio;

import com.futbolscout.dominio.excepcion.RecursoNoEncontradoExcepcion;
import com.futbolscout.dominio.excepcion.ReglaNegocioExcepcion;
import com.futbolscout.dominio.modelo.CategoriaRepuesto;
import com.futbolscout.dominio.modelo.Repuesto;
import com.futbolscout.dominio.puerto.entrada.RepuestoUseCase;
import com.futbolscout.dominio.puerto.salida.RepuestoRepositoryPort;

import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio de aplicación para la gestión de repuestos, inventario y control de stock.
 */
public class RepuestoService implements RepuestoUseCase {

    private final RepuestoRepositoryPort repuestoRepository;

    public RepuestoService(RepuestoRepositoryPort repuestoRepository) {
        this.repuestoRepository = repuestoRepository;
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

        int stock = (stockInicial != null && stockInicial >= 0) ? stockInicial : 0;
        int min = (stockMinimo != null && stockMinimo >= 0) ? stockMinimo : 5;
        BigDecimal costo = (costoCompra != null && costoCompra.compareTo(BigDecimal.ZERO) >= 0) ? costoCompra : BigDecimal.ZERO;

        Repuesto repuesto = new Repuesto(null, oemLimpio, nombre.trim(), categoria, marca, stock, min, precioVenta, costo, ubicacion);
        return repuestoRepository.guardar(repuesto);
    }

    @Override
    public Repuesto ingresarStock(Long id, int cantidad) {
        if (cantidad <= 0) {
            throw new ReglaNegocioExcepcion("La cantidad a ingresar al stock debe ser mayor a cero");
        }
        Repuesto repuesto = obtenerPorId(id);
        repuesto.aumentarStock(cantidad);
        return repuestoRepository.guardar(repuesto);
    }

    @Override
    public Repuesto descontarStock(Long id, int cantidad) {
        if (cantidad <= 0) {
            throw new ReglaNegocioExcepcion("La cantidad a descontar del stock debe ser mayor a cero");
        }
        Repuesto repuesto = obtenerPorId(id);
        try {
            repuesto.descontarStock(cantidad);
        } catch (IllegalStateException e) {
            throw new ReglaNegocioExcepcion(e.getMessage());
        }
        return repuestoRepository.guardar(repuesto);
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
