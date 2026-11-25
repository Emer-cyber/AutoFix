package com.futbolscout.infraestructura.adaptador.entrada.rest;

import com.futbolscout.dominio.modelo.EntradaListaSeguimiento;
import com.futbolscout.dominio.modelo.Jugador;
import com.futbolscout.dominio.modelo.PosicionJugador;
import com.futbolscout.dominio.modelo.Usuario;
import com.futbolscout.dominio.puerto.entrada.AutenticacionUseCase;
import com.futbolscout.dominio.puerto.entrada.VisoriaUseCase;
import com.futbolscout.infraestructura.adaptador.entrada.rest.dto.AgregarSeguimientoDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/visoria")
@Tag(name = "4. Visoría & Scouting", description = "Endpoints para búsqueda avanzada de talentos, filtros de rendimiento y lista de seguimiento del scout")
public class VisoriaController {

    private final VisoriaUseCase visoriaUseCase;
    private final AutenticacionUseCase autenticacionUseCase;

    public VisoriaController(VisoriaUseCase visoriaUseCase, AutenticacionUseCase autenticacionUseCase) {
        this.visoriaUseCase = visoriaUseCase;
        this.autenticacionUseCase = autenticacionUseCase;
    }

    @GetMapping("/jugadores")
    @Operation(summary = "Filtrar talentos por posición, edad y goles anotados (Requiere rol VISOR u ORGANIZADOR)")
    public ResponseEntity<List<Jugador>> buscarTalentos(
            @RequestParam(required = false) PosicionJugador posicion,
            @RequestParam(required = false) Integer edadMinima,
            @RequestParam(required = false) Integer edadMaxima,
            @RequestParam(required = false) Integer golesMinimos) {
        return ResponseEntity.ok(visoriaUseCase.buscarTalentos(posicion, edadMinima, edadMaxima, golesMinimos));
    }

    @PostMapping("/seguimiento")
    @Operation(summary = "Agregar o actualizar jugador en la lista de seguimiento del visor (Requiere rol VISOR)")
    public ResponseEntity<EntradaListaSeguimiento> agregarASeguimiento(@Valid @RequestBody AgregarSeguimientoDTO dto) {
        Long visorId = obtenerVisorIdAutenticado();
        EntradaListaSeguimiento entrada = visoriaUseCase.agregarJugadorASeguimiento(
                visorId,
                dto.jugadorId(),
                dto.calificacion(),
                dto.notas()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(entrada);
    }

    @GetMapping("/seguimiento")
    @Operation(summary = "Obtener la lista de seguimiento del visor autenticado (Requiere rol VISOR)")
    public ResponseEntity<List<EntradaListaSeguimiento>> obtenerSeguimiento() {
        Long visorId = obtenerVisorIdAutenticado();
        return ResponseEntity.ok(visoriaUseCase.obtenerListaSeguimiento(visorId));
    }

    @DeleteMapping("/seguimiento/{jugadorId}")
    @Operation(summary = "Remover un jugador de la lista de seguimiento (Requiere rol VISOR)")
    public ResponseEntity<Void> removerDeSeguimiento(@PathVariable Long jugadorId) {
        Long visorId = obtenerVisorIdAutenticado();
        visoriaUseCase.removerDeSeguimiento(visorId, jugadorId);
        return ResponseEntity.noContent().build();
    }

    private Long obtenerVisorIdAutenticado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new org.springframework.security.access.AccessDeniedException("Usuario no autenticado");
        }
        Usuario usuario = autenticacionUseCase.obtenerUsuarioPorUsername(auth.getName());
        return usuario.getId();
    }
}
