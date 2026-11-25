package com.futbolscout.infraestructura.adaptador.entrada.rest;

import com.futbolscout.dominio.modelo.EstadoOrdenTrabajo;
import com.futbolscout.dominio.modelo.OrdenTrabajo;
import com.futbolscout.dominio.puerto.entrada.OrdenTrabajoUseCase;
import com.futbolscout.infraestructura.adaptador.entrada.rest.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ordenes-trabajo")
@Tag(name = "AutoFix - 5. Órdenes de Trabajo", description = "Endpoints para el ciclo de vida de OTs, servicios, repuestos y facturación")
public class OrdenTrabajoController {

    private final OrdenTrabajoUseCase ordenTrabajoUseCase;

    public OrdenTrabajoController(OrdenTrabajoUseCase ordenTrabajoUseCase) {
        this.ordenTrabajoUseCase = ordenTrabajoUseCase;
    }

    @PostMapping
    @Operation(summary = "Abrir nueva Orden de Trabajo para un vehículo en taller")
    public ResponseEntity<OrdenTrabajo> abrirOrden(@Valid @RequestBody AbrirOrdenTrabajoDTO dto) {
        OrdenTrabajo ot = ordenTrabajoUseCase.abrirOrden(
                dto.vehiculoId(),
                dto.fallaReportada(),
                dto.fechaEstimadaEntrega(),
                dto.observaciones()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ot);
    }

    @PostMapping("/{id}/asignar-mecanico")
    @Operation(summary = "Asignar mecánico técnico responsable e ingresar diagnóstico preliminar")
    public ResponseEntity<OrdenTrabajo> asignarMecanico(@PathVariable Long id, @Valid @RequestBody AsignarMecanicoDTO dto) {
        return ResponseEntity.ok(ordenTrabajoUseCase.asignarMecanico(id, dto.mecanicoId(), dto.diagnosticoInicial()));
    }

    @PostMapping("/{id}/servicios")
    @Operation(summary = "Agregar servicio de mano de obra a la orden")
    public ResponseEntity<OrdenTrabajo> agregarServicio(@PathVariable Long id, @Valid @RequestBody AgregarServicioDTO dto) {
        return ResponseEntity.ok(ordenTrabajoUseCase.agregarServicio(id, dto.descripcion(), dto.costo()));
    }

    @PostMapping("/{id}/repuestos")
    @Operation(summary = "Consumir repuesto de almacén y cargarlo a la orden (descuenta stock)")
    public ResponseEntity<OrdenTrabajo> agregarRepuesto(@PathVariable Long id, @Valid @RequestBody AgregarRepuestoOTDTO dto) {
        return ResponseEntity.ok(ordenTrabajoUseCase.agregarRepuesto(id, dto.repuestoId(), dto.cantidad()));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Actualizar el estado del flujo de trabajo de la orden")
    public ResponseEntity<OrdenTrabajo> cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambiarEstadoOTDTO dto) {
        return ResponseEntity.ok(ordenTrabajoUseCase.cambiarEstado(id, dto.estado()));
    }

    @PostMapping("/{id}/liquidar")
    @Operation(summary = "Liquidar y finalizar orden (recalcula costos totales y fija estado FINALIZADO)")
    public ResponseEntity<OrdenTrabajo> liquidarYFinalizar(@PathVariable Long id, @RequestBody(required = false) FinalizarOTDTO dto) {
        String diagnostico = dto != null ? dto.diagnosticoFinal() : null;
        return ResponseEntity.ok(ordenTrabajoUseCase.liquidarYFinalizar(id, diagnostico));
    }

    @PostMapping("/{id}/entregar")
    @Operation(summary = "Registrar entrega del vehículo reparado al cliente (fija estado ENTREGADO y fecha de salida)")
    public ResponseEntity<OrdenTrabajo> entregarVehiculo(@PathVariable Long id) {
        return ResponseEntity.ok(ordenTrabajoUseCase.entregarVehiculo(id));
    }

    @GetMapping
    @Operation(summary = "Listar todas las órdenes de trabajo registradas")
    public ResponseEntity<List<OrdenTrabajo>> listarTodas() {
        return ResponseEntity.ok(ordenTrabajoUseCase.listarTodas());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar orden de trabajo por ID con detalle de mano de obra y repuestos")
    public ResponseEntity<OrdenTrabajo> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(ordenTrabajoUseCase.obtenerPorId(id));
    }

    @GetMapping("/codigo/{codigoOT}")
    @Operation(summary = "Consultar orden de trabajo por su código único")
    public ResponseEntity<OrdenTrabajo> obtenerPorCodigo(@PathVariable String codigoOT) {
        return ResponseEntity.ok(ordenTrabajoUseCase.obtenerPorCodigo(codigoOT));
    }

    @GetMapping("/historial/placa/{placa}")
    @Operation(summary = "Consultar historial completo de servicios y reparaciones por placa vehicular")
    public ResponseEntity<List<OrdenTrabajo>> consultarHistorialPorPlaca(@PathVariable String placa) {
        return ResponseEntity.ok(ordenTrabajoUseCase.consultarHistorialPorPlaca(placa));
    }

    @GetMapping("/mecanico/{mecanicoId}")
    @Operation(summary = "Listar órdenes de trabajo asignadas a un mecánico")
    public ResponseEntity<List<OrdenTrabajo>> listarPorMecanico(@PathVariable Long mecanicoId) {
        return ResponseEntity.ok(ordenTrabajoUseCase.listarPorMecanico(mecanicoId));
    }

    @GetMapping("/estado/{estado}")
    @Operation(summary = "Filtrar órdenes de trabajo por estado del taller")
    public ResponseEntity<List<OrdenTrabajo>> listarPorEstado(@PathVariable EstadoOrdenTrabajo estado) {
        return ResponseEntity.ok(ordenTrabajoUseCase.listarPorEstado(estado));
    }
}
