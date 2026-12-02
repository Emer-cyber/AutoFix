package com.autofixpro.infraestructura.adaptador.entrada.rest;

import com.autofixpro.dominio.modelo.CategoriaRepuesto;
import com.autofixpro.dominio.modelo.Repuesto;
import com.autofixpro.dominio.puerto.entrada.RepuestoUseCase;
import com.autofixpro.infraestructura.adaptador.entrada.rest.dto.AjustarStockDTO;
import com.autofixpro.infraestructura.adaptador.entrada.rest.dto.CrearRepuestoDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/repuestos")
@Tag(name = "AutoFix - 4. Repuestos & Almacén", description = "Endpoints para inventario, catálogo y control de stock")
public class RepuestoController {

    private final RepuestoUseCase repuestoUseCase;

    public RepuestoController(RepuestoUseCase repuestoUseCase) {
        this.repuestoUseCase = repuestoUseCase;
    }

    @GetMapping("/{id}/movimientos")
    @Operation(summary = "Historial de entradas y salidas de un repuesto (últimos 200)")
    public java.util.List<com.autofixpro.dominio.modelo.MovimientoInventario> movimientos(@PathVariable Long id) {
        return repuestoUseCase.listarMovimientos(id);
    }

    @PostMapping
    @Operation(summary = "Registrar nuevo repuesto en el catálogo")
    public ResponseEntity<Repuesto> registrar(@Valid @RequestBody CrearRepuestoDTO dto) {
        Repuesto repuesto = repuestoUseCase.registrarRepuesto(
                dto.codigoOEM(),
                dto.nombre(),
                dto.categoria(),
                dto.marca(),
                dto.stockInicial(),
                dto.stockMinimo(),
                dto.precioVenta(),
                dto.costoCompra(),
                dto.ubicacion()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(repuesto);
    }

    @PostMapping("/{id}/ingreso-stock")
    @Operation(summary = "Registrar ingreso de mercancía / reabastecimiento de stock")
    public ResponseEntity<Repuesto> ingresarStock(@PathVariable Long id, @Valid @RequestBody AjustarStockDTO dto) {
        return ResponseEntity.ok(repuestoUseCase.ingresarStock(id, dto.cantidad()));
    }

    @PostMapping("/{id}/despacho-stock")
    @Operation(summary = "Registrar salida directa / ajuste de stock de repuesto")
    public ResponseEntity<Repuesto> descontarStock(@PathVariable Long id, @Valid @RequestBody AjustarStockDTO dto) {
        return ResponseEntity.ok(repuestoUseCase.descontarStock(id, dto.cantidad()));
    }

    @GetMapping
    @Operation(summary = "Listar catálogo completo de repuestos")
    public ResponseEntity<List<Repuesto>> listarCatalogo() {
        return ResponseEntity.ok(repuestoUseCase.listarCatalogo());
    }

    @GetMapping("/alertas-stock")
    @Operation(summary = "Listar alertas de repuestos en nivel crítico / bajo stock mínimo")
    public ResponseEntity<List<Repuesto>> listarAlertasBajoStock() {
        return ResponseEntity.ok(repuestoUseCase.listarAlertasBajoStock());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener repuesto por ID")
    public ResponseEntity<Repuesto> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(repuestoUseCase.obtenerPorId(id));
    }

    @GetMapping("/categoria/{categoria}")
    @Operation(summary = "Filtrar repuestos por categoría")
    public ResponseEntity<List<Repuesto>> listarPorCategoria(@PathVariable CategoriaRepuesto categoria) {
        return ResponseEntity.ok(repuestoUseCase.listarPorCategoria(categoria));
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar repuestos por término o nombre")
    public ResponseEntity<List<Repuesto>> buscarPorTermino(@RequestParam(required = false) String termino) {
        return ResponseEntity.ok(repuestoUseCase.buscarPorTermino(termino));
    }
}
