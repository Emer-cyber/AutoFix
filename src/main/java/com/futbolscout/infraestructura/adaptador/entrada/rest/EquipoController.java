package com.futbolscout.infraestructura.adaptador.entrada.rest;

import com.futbolscout.dominio.excepcion.RecursoNoEncontradoExcepcion;
import com.futbolscout.dominio.modelo.Equipo;
import com.futbolscout.dominio.modelo.Jugador;
import com.futbolscout.dominio.puerto.salida.EquipoRepositoryPort;
import com.futbolscout.dominio.puerto.salida.JugadorRepositoryPort;
import com.futbolscout.infraestructura.adaptador.entrada.rest.dto.CrearEquipoDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/equipos")
@Tag(name = "5. Equipos", description = "Endpoints para registro y consulta de clubes deportivos")
public class EquipoController {

    private final EquipoRepositoryPort equipoRepository;
    private final JugadorRepositoryPort jugadorRepository;

    public EquipoController(EquipoRepositoryPort equipoRepository, JugadorRepositoryPort jugadorRepository) {
        this.equipoRepository = equipoRepository;
        this.jugadorRepository = jugadorRepository;
    }

    @PostMapping
    @Operation(summary = "Crear nuevo equipo de fútbol (Requiere rol ORGANIZADOR)")
    public ResponseEntity<Equipo> crear(@Valid @RequestBody CrearEquipoDTO dto) {
        Equipo equipo = new Equipo(null, dto.nombre(), dto.ciudad(), dto.categoria(), dto.escudoUrl());
        return ResponseEntity.status(HttpStatus.CREATED).body(equipoRepository.guardar(equipo));
    }

    @GetMapping
    @Operation(summary = "Listar todos los equipos (Público)")
    public ResponseEntity<List<Equipo>> listar() {
        return ResponseEntity.ok(equipoRepository.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener equipo por ID (Público)")
    public ResponseEntity<Equipo> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(equipoRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Equipo no encontrado con ID: " + id)));
    }

    @GetMapping("/{id}/jugadores")
    @Operation(summary = "Listar plantel de jugadores de un equipo (Público)")
    public ResponseEntity<List<Jugador>> listarPlantel(@PathVariable Long id) {
        return ResponseEntity.ok(jugadorRepository.listarPorEquipoId(id));
    }
}
