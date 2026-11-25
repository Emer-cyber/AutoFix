package com.futbolscout.infraestructura.adaptador.entrada.rest;

import com.futbolscout.dominio.modelo.EventoPartido;
import com.futbolscout.dominio.modelo.Partido;
import com.futbolscout.dominio.puerto.entrada.PartidoUseCase;
import com.futbolscout.infraestructura.adaptador.entrada.rest.dto.CorregirMarcadorDTO;
import com.futbolscout.infraestructura.adaptador.entrada.rest.dto.RegistrarGolDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/partidos")
@Tag(name = "3. Partidos & Arbitraje", description = "Endpoints para inicio de partidos, registro de goles en vivo, corrección de marcadores y cierre de actas")
public class PartidoController {

    private final PartidoUseCase partidoUseCase;

    public PartidoController(PartidoUseCase partidoUseCase) {
        this.partidoUseCase = partidoUseCase;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener partido por ID (Público)")
    public ResponseEntity<Partido> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(partidoUseCase.obtenerPartidoPorId(id));
    }

    @GetMapping("/torneo/{torneoId}")
    @Operation(summary = "Listar partidos de un torneo (Público)")
    public ResponseEntity<List<Partido>> listarPorTorneo(@PathVariable Long torneoId) {
        return ResponseEntity.ok(partidoUseCase.listarPartidosPorTorneo(torneoId));
    }

    @PostMapping("/{id}/iniciar")
    @Operation(summary = "Poner partido EN_JUEGO (Requiere rol ARBITRO u ORGANIZADOR)")
    public ResponseEntity<Partido> iniciar(@PathVariable Long id) {
        return ResponseEntity.ok(partidoUseCase.iniciarPartido(id));
    }

    @PostMapping("/{id}/goles")
    @Operation(summary = "Registrar un gol en vivo: actualiza marcador, suma gol a jugador y recalcula tabla en tiempo real (Requiere rol ARBITRO)")
    public ResponseEntity<Partido> registrarGol(@PathVariable Long id, @Valid @RequestBody RegistrarGolDTO dto) {
        return ResponseEntity.ok(partidoUseCase.registrarGol(id, dto.jugadorId(), dto.equipoId(), dto.minuto()));
    }

    @PutMapping("/{id}/marcador")
    @Operation(summary = "Corregir marcador de un partido y recalcular tabla atómicamente (Requiere rol ARBITRO u ORGANIZADOR)")
    public ResponseEntity<Partido> corregirMarcador(@PathVariable Long id, @Valid @RequestBody CorregirMarcadorDTO dto) {
        return ResponseEntity.ok(partidoUseCase.corregirMarcador(id, dto.golesLocal(), dto.golesVisitante()));
    }

    @PostMapping("/{id}/finalizar")
    @Operation(summary = "Cerrar partido y acta oficial (Requiere rol ARBITRO u ORGANIZADOR)")
    public ResponseEntity<Partido> finalizar(@PathVariable Long id) {
        return ResponseEntity.ok(partidoUseCase.finalizarPartido(id));
    }

    @GetMapping("/{id}/eventos")
    @Operation(summary = "Consultar acta de incidencias y goles del partido (Público)")
    public ResponseEntity<List<EventoPartido>> listarEventos(@PathVariable Long id) {
        return ResponseEntity.ok(partidoUseCase.listarEventosPorPartido(id));
    }
}
