package com.futbolscout.infraestructura.adaptador.entrada.rest;

import com.futbolscout.dominio.modelo.EspecialidadMecanico;
import com.futbolscout.dominio.modelo.Mecanico;
import com.futbolscout.dominio.puerto.entrada.MecanicoUseCase;
import com.futbolscout.infraestructura.adaptador.entrada.rest.dto.CambiarEstadoMecanicoDTO;
import com.futbolscout.infraestructura.adaptador.entrada.rest.dto.CrearMecanicoDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/mecanicos")
@Tag(name = "AutoFix - 3. Mecánicos", description = "Endpoints para el personal técnico, especialidades y disponibilidad")
public class MecanicoController {

    private final MecanicoUseCase mecanicoUseCase;

    public MecanicoController(MecanicoUseCase mecanicoUseCase) {
        this.mecanicoUseCase = mecanicoUseCase;
    }

    @PostMapping
    @Operation(summary = "Registrar nuevo mecánico en el taller")
    public ResponseEntity<Mecanico> registrar(@Valid @RequestBody CrearMecanicoDTO dto) {
        Mecanico mecanico = mecanicoUseCase.registrarMecanico(
                dto.usuarioId(),
                dto.nombre(),
                dto.apellido(),
                dto.especialidad(),
                dto.telefono(),
                dto.email()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(mecanico);
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambiar estado activo/inactivo del mecánico")
    public ResponseEntity<Mecanico> cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambiarEstadoMecanicoDTO dto) {
        return ResponseEntity.ok(mecanicoUseCase.cambiarEstadoActivo(id, dto.activo()));
    }

    @GetMapping
    @Operation(summary = "Listar todos los mecánicos")
    public ResponseEntity<List<Mecanico>> listarTodos() {
        return ResponseEntity.ok(mecanicoUseCase.listarTodos());
    }

    @GetMapping("/activos")
    @Operation(summary = "Listar únicamente mecánicos activos y disponibles")
    public ResponseEntity<List<Mecanico>> listarActivos() {
        return ResponseEntity.ok(mecanicoUseCase.listarActivos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener mecánico por ID")
    public ResponseEntity<Mecanico> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(mecanicoUseCase.obtenerPorId(id));
    }

    @GetMapping("/especialidad/{especialidad}")
    @Operation(summary = "Listar mecánicos por especialidad técnica")
    public ResponseEntity<List<Mecanico>> listarPorEspecialidad(@PathVariable EspecialidadMecanico especialidad) {
        return ResponseEntity.ok(mecanicoUseCase.listarPorEspecialidad(especialidad));
    }
}
