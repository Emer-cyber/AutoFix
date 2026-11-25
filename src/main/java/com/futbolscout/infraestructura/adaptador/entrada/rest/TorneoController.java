package com.futbolscout.infraestructura.adaptador.entrada.rest;

import com.futbolscout.dominio.modelo.EntradaTablaPosicion;
import com.futbolscout.dominio.modelo.Partido;
import com.futbolscout.dominio.modelo.Torneo;
import com.futbolscout.dominio.puerto.entrada.TablaPosicionUseCase;
import com.futbolscout.dominio.puerto.entrada.TorneoUseCase;
import com.futbolscout.infraestructura.adaptador.entrada.rest.dto.CrearTorneoRequestDTO;
import com.futbolscout.infraestructura.adaptador.entrada.rest.dto.RegistrarEquipoTorneoDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/torneos")
@Tag(name = "2. Torneos & Fixture", description = "Endpoints para creación de torneos, asignación de equipos, fixture Round-Robin y tabla de posiciones")
public class TorneoController {

    private final TorneoUseCase torneoUseCase;
    private final TablaPosicionUseCase tablaPosicionUseCase;

    public TorneoController(TorneoUseCase torneoUseCase, TablaPosicionUseCase tablaPosicionUseCase) {
        this.torneoUseCase = torneoUseCase;
        this.tablaPosicionUseCase = tablaPosicionUseCase;
    }

    @PostMapping
    @Operation(summary = "Crear nuevo torneo deportivo (Requiere rol ORGANIZADOR)")
    public ResponseEntity<Torneo> crearTorneo(@Valid @RequestBody CrearTorneoRequestDTO dto) {
        Torneo torneo = torneoUseCase.crearTorneo(dto.nombre(), dto.categoria(), dto.fechaInicio(), dto.fechaFin());
        return ResponseEntity.status(HttpStatus.CREATED).body(torneo);
    }

    @GetMapping
    @Operation(summary = "Listar todos los torneos registrados (Público)")
    public ResponseEntity<List<Torneo>> listarTorneos() {
        return ResponseEntity.ok(torneoUseCase.listarTorneos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener detalle de un torneo por ID (Público)")
    public ResponseEntity<Torneo> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(torneoUseCase.obtenerTorneoPorId(id));
    }

    @PostMapping("/{id}/equipos")
    @Operation(summary = "Registrar un equipo en el torneo (Requiere rol ORGANIZADOR)")
    public ResponseEntity<Torneo> registrarEquipo(@PathVariable Long id, @Valid @RequestBody RegistrarEquipoTorneoDTO dto) {
        return ResponseEntity.ok(torneoUseCase.registrarEquipoEnTorneo(id, dto.equipoId()));
    }

    @PostMapping("/{id}/fixture")
    @Operation(summary = "Generar fixture automático Round-Robin de todos contra todos (Requiere rol ORGANIZADOR)")
    public ResponseEntity<List<Partido>> generarFixture(@PathVariable Long id) {
        return ResponseEntity.ok(torneoUseCase.generarFixture(id));
    }

    @GetMapping("/{id}/tabla")
    @Operation(summary = "Consultar tabla de posiciones en tiempo real ordenada oficialmente (Público)")
    public ResponseEntity<List<EntradaTablaPosicion>> obtenerTabla(@PathVariable Long id) {
        return ResponseEntity.ok(tablaPosicionUseCase.obtenerTablaPorTorneo(id));
    }

    @PostMapping("/{id}/tabla/recalcular")
    @Operation(summary = "Forzar recálculo atómico de la tabla de posiciones (Requiere rol ORGANIZADOR o ARBITRO)")
    public ResponseEntity<List<EntradaTablaPosicion>> recalcularTabla(@PathVariable Long id) {
        return ResponseEntity.ok(tablaPosicionUseCase.recalcularTabla(id));
    }
}
