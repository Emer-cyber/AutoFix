package com.futbolscout.infraestructura.adaptador.entrada.rest;

import com.futbolscout.dominio.modelo.Usuario;
import com.futbolscout.dominio.puerto.entrada.AutenticacionUseCase;
import com.futbolscout.infraestructura.adaptador.entrada.rest.dto.LoginRequestDTO;
import com.futbolscout.infraestructura.adaptador.entrada.rest.dto.RegistroRequestDTO;
import com.futbolscout.infraestructura.adaptador.entrada.rest.dto.TokenResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/autenticacion")
@Tag(name = "1. Autenticación", description = "Endpoints para inicio de sesión y registro de usuarios con JWT")
public class AutenticacionController {

    private final AutenticacionUseCase autenticacionUseCase;

    public AutenticacionController(AutenticacionUseCase autenticacionUseCase) {
        this.autenticacionUseCase = autenticacionUseCase;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión y obtener token JWT")
    public ResponseEntity<TokenResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        String token = autenticacionUseCase.autenticarYGenerarToken(dto.username(), dto.password());
        Usuario usuario = autenticacionUseCase.obtenerUsuarioPorUsername(dto.username());
        return ResponseEntity.ok(TokenResponseDTO.de(
                token,
                usuario.getUsername(),
                usuario.getNombreCompleto(),
                usuario.getRol().name()
        ));
    }

    @PostMapping("/registro")
    @Operation(summary = "Registrar nuevo usuario (ORGANIZADOR, ARBITRO, VISOR)")
    public ResponseEntity<Usuario> registro(@Valid @RequestBody RegistroRequestDTO dto) {
        Usuario usuario = autenticacionUseCase.registrarUsuario(
                dto.username(),
                dto.password(),
                dto.nombreCompleto(),
                dto.email(),
                dto.rol()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
    }

    @GetMapping("/perfil")
    @Operation(summary = "Obtener el perfil del usuario autenticado actual")
    public ResponseEntity<Usuario> perfil() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Usuario usuario = autenticacionUseCase.obtenerUsuarioPorUsername(auth.getName());
        return ResponseEntity.ok(usuario);
    }
}
