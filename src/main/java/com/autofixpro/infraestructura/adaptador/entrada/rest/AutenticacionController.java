package com.autofixpro.infraestructura.adaptador.entrada.rest;

import com.autofixpro.dominio.modelo.Usuario;
import com.autofixpro.dominio.modelo.Rol;
import com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion;
import com.autofixpro.infraestructura.adaptador.entrada.rest.dto.PerfilUsuarioDTO;
import com.autofixpro.dominio.puerto.entrada.AutenticacionUseCase;
import com.autofixpro.infraestructura.adaptador.entrada.rest.dto.LoginRequestDTO;
import com.autofixpro.infraestructura.adaptador.entrada.rest.dto.RegistroRequestDTO;
import com.autofixpro.infraestructura.adaptador.entrada.rest.dto.TokenResponseDTO;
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
    @Operation(summary = "Registrar cuenta de cliente; las cuentas del personal requieren administrador")
    public ResponseEntity<PerfilUsuarioDTO> registro(@Valid @RequestBody RegistroRequestDTO dto) {
        if (dto.rol() != Rol.CLIENTE) throw new ReglaNegocioExcepcion("El registro público solo permite cuentas CLIENTE");
        Usuario usuario = autenticacionUseCase.registrarUsuario(
                dto.username(),
                dto.password(),
                dto.nombreCompleto(),
                dto.email(),
                dto.rol()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(PerfilUsuarioDTO.de(usuario));
    }

    @PostMapping("/usuarios")
    @Operation(summary = "Crear cuenta del personal (solo ADMIN o JEFE_TALLER)")
    public ResponseEntity<PerfilUsuarioDTO> crearPersonal(@Valid @RequestBody RegistroRequestDTO dto) {
        Usuario usuario = autenticacionUseCase.registrarUsuario(dto.username(), dto.password(), dto.nombreCompleto(), dto.email(), dto.rol());
        return ResponseEntity.status(HttpStatus.CREATED).body(PerfilUsuarioDTO.de(usuario));
    }

    @GetMapping("/perfil")
    @Operation(summary = "Obtener el perfil del usuario autenticado actual")
    public ResponseEntity<PerfilUsuarioDTO> perfil() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Usuario usuario = autenticacionUseCase.obtenerUsuarioPorUsername(auth.getName());
        return ResponseEntity.ok(PerfilUsuarioDTO.de(usuario));
    }
}
