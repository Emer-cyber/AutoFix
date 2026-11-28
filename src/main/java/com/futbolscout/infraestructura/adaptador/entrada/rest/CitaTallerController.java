package com.futbolscout.infraestructura.adaptador.entrada.rest;

import com.futbolscout.dominio.modelo.CitaTaller;
import com.futbolscout.dominio.modelo.EstadoCita;
import com.futbolscout.dominio.puerto.entrada.CitaTallerUseCase;
import com.futbolscout.infraestructura.adaptador.entrada.rest.dto.ConfirmarCitaDTO;
import com.futbolscout.infraestructura.adaptador.entrada.rest.dto.RechazarCitaDTO;
import com.futbolscout.infraestructura.adaptador.entrada.rest.dto.SolicitarCitaDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/citas")
@Tag(name = "AutoFix - 6. Citas y Solicitudes de Taller", description = "Endpoints para la gestión y confirmación de citas de clientes")
public class CitaTallerController {

    private final CitaTallerUseCase citaUseCase;

    public CitaTallerController(CitaTallerUseCase citaUseCase) {
        this.citaUseCase = citaUseCase;
    }

    @PostMapping
    @Operation(summary = "Solicitar nueva cita de atención en taller (Cliente)")
    public ResponseEntity<CitaTaller> solicitarCita(@Valid @RequestBody SolicitarCitaDTO dto) {
        CitaTaller cita = citaUseCase.solicitarCita(
                dto.placa(),
                dto.motivoFalla(),
                dto.fechaDeseada(),
                dto.turnoDeseado(),
                dto.nombreCliente(),
                dto.telefono(),
                dto.marca(),
                dto.modelo(),
                dto.anio(),
                dto.kilometraje(),
                dto.combustible()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(cita);
    }

    @GetMapping("/placa/{placa}")
    @Operation(summary = "Consultar citas y notificaciones registradas para una placa vehicular (Cliente)")
    public ResponseEntity<List<CitaTaller>> consultarPorPlaca(@PathVariable String placa) {
        return ResponseEntity.ok(citaUseCase.listarPorPlaca(placa));
    }

    @GetMapping
    @Operation(summary = "Listar citas registradas en el taller con filtro opcional de estado")
    public ResponseEntity<List<CitaTaller>> listarCitas(@RequestParam(required = false) EstadoCita estado) {
        if (estado != null) {
            return ResponseEntity.ok(citaUseCase.listarPorEstado(estado));
        }
        return ResponseEntity.ok(citaUseCase.listarTodas());
    }

    @GetMapping("/pendientes")
    @Operation(summary = "Listar solicitudes de citas pendientes para la campanita del personal de taller")
    public ResponseEntity<List<CitaTaller>> listarPendientes() {
        return ResponseEntity.ok(citaUseCase.listarPendientes());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar detalle de una cita por su ID")
    public ResponseEntity<CitaTaller> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(citaUseCase.obtenerPorId(id));
    }

    @PostMapping("/{id}/confirmar")
    @Operation(summary = "Confirmar cita y asignar hora de atención (Personal de Taller)")
    public ResponseEntity<CitaTaller> confirmarCita(@PathVariable Long id, @RequestBody(required = false) ConfirmarCitaDTO dto) {
        String hora = (dto != null) ? dto.horaConfirmada() : null;
        String msg = (dto != null) ? dto.mensajeRespuesta() : null;
        return ResponseEntity.ok(citaUseCase.confirmarCita(id, hora, msg));
    }

    @PostMapping("/{id}/rechazar")
    @Operation(summary = "Rechazar solicitud de cita por capacidad del taller (Personal de Taller)")
    public ResponseEntity<CitaTaller> rechazarCita(@PathVariable Long id, @RequestBody(required = false) RechazarCitaDTO dto) {
        String motivo = (dto != null) ? dto.motivoRechazo() : null;
        return ResponseEntity.ok(citaUseCase.rechazarCita(id, motivo));
    }

    @PatchMapping("/{id}/leida")
    @Operation(summary = "Marcar notificación de cita como leída por el cliente")
    public ResponseEntity<CitaTaller> marcarLeida(@PathVariable Long id) {
        return ResponseEntity.ok(citaUseCase.marcarLeidaPorCliente(id));
    }
}
