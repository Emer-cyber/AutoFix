package com.futbolscout.infraestructura.adaptador.entrada.rest;

import com.futbolscout.dominio.excepcion.RecursoNoEncontradoExcepcion;
import com.futbolscout.dominio.modelo.Jugador;
import com.futbolscout.dominio.puerto.salida.JugadorRepositoryPort;
import com.futbolscout.infraestructura.adaptador.entrada.rest.dto.CrearJugadorDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/jugadores")
@Tag(name = "6. Jugadores", description = "Endpoints para registro y consulta individual de futbolistas")
public class JugadorController {

    private final JugadorRepositoryPort jugadorRepository;

    public JugadorController(JugadorRepositoryPort jugadorRepository) {
        this.jugadorRepository = jugadorRepository;
    }

    @PostMapping
    @Operation(summary = "Registrar nuevo jugador en un equipo (Requiere rol ORGANIZADOR)")
    public ResponseEntity<Jugador> crear(@Valid @RequestBody CrearJugadorDTO dto) {
        Jugador jugador = new Jugador(
                null,
                dto.equipoId(),
                dto.nombre(),
                dto.apellido(),
                dto.edad(),
                dto.dorsal(),
                dto.posicion(),
                dto.pieHabil(),
                dto.estaturaMetros(),
                0,
                0,
                0
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(jugadorRepository.guardar(jugador));
    }

    @GetMapping
    @Operation(summary = "Listar todos los futbolistas registrados (Público)")
    public ResponseEntity<List<Jugador>> listar() {
        return ResponseEntity.ok(jugadorRepository.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener ficha técnica de un futbolista por ID (Público)")
    public ResponseEntity<Jugador> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(jugadorRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Jugador no encontrado con ID: " + id)));
    }
}
