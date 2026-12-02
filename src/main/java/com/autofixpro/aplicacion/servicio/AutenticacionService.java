package com.autofixpro.aplicacion.servicio;

import com.autofixpro.dominio.excepcion.RecursoNoEncontradoExcepcion;
import com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion;
import com.autofixpro.dominio.modelo.Rol;
import com.autofixpro.dominio.modelo.Usuario;
import com.autofixpro.dominio.puerto.entrada.AutenticacionUseCase;
import com.autofixpro.dominio.puerto.salida.CifradorPasswordPort;
import com.autofixpro.dominio.puerto.salida.ProveedorTokenPort;
import com.autofixpro.dominio.puerto.salida.UsuarioRepositoryPort;

public class AutenticacionService implements AutenticacionUseCase {

    private final UsuarioRepositoryPort usuarioRepository;
    private final CifradorPasswordPort cifradorPassword;
    private final ProveedorTokenPort proveedorToken;

    public AutenticacionService(UsuarioRepositoryPort usuarioRepository,
                                CifradorPasswordPort cifradorPassword,
                                ProveedorTokenPort proveedorToken) {
        this.usuarioRepository = usuarioRepository;
        this.cifradorPassword = cifradorPassword;
        this.proveedorToken = proveedorToken;
    }

    @Override
    public Usuario registrarUsuario(String username, String password, String nombreCompleto, String email, Rol rol) {
        if (usuarioRepository.existePorUsername(username)) {
            throw new ReglaNegocioExcepcion("El nombre de usuario '" + username + "' ya se encuentra registrado");
        }
        if (usuarioRepository.existePorEmail(email)) {
            throw new ReglaNegocioExcepcion("El correo electrónico '" + email + "' ya se encuentra registrado");
        }
        if (password == null || password.length() < 6) {
            throw new ReglaNegocioExcepcion("La contraseña debe tener al menos 6 caracteres");
        }

        String passwordCifrado = cifradorPassword.cifrar(password);
        Usuario nuevoUsuario = new Usuario(null, username, passwordCifrado, nombreCompleto, email, rol, true);
        return usuarioRepository.guardar(nuevoUsuario);
    }

    @Override
    public String autenticarYGenerarToken(String username, String password) {
        Usuario usuario = usuarioRepository.buscarPorUsername(username)
                .orElseThrow(() -> new com.autofixpro.dominio.excepcion.CredencialesInvalidasExcepcion());

        if (!usuario.isActivo()) {
            throw new com.autofixpro.dominio.excepcion.CredencialesInvalidasExcepcion();
        }

        if (!cifradorPassword.coincide(password, usuario.getPasswordHash())) {
            throw new com.autofixpro.dominio.excepcion.CredencialesInvalidasExcepcion();
        }

        return proveedorToken.generarToken(usuario);
    }

    @Override
    public Usuario obtenerUsuarioPorUsername(String username) {
        return usuarioRepository.buscarPorUsername(username)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Usuario no encontrado: " + username));
    }
}
