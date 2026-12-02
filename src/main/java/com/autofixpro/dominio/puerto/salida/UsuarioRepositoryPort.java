package com.autofixpro.dominio.puerto.salida;

import com.autofixpro.dominio.modelo.Usuario;
import java.util.Optional;

public interface UsuarioRepositoryPort {
    Usuario guardar(Usuario usuario);
    Optional<Usuario> buscarPorId(Long id);
    Optional<Usuario> buscarPorUsername(String username);
    Optional<Usuario> buscarPorEmail(String email);
    boolean existePorUsername(String username);
    boolean existePorEmail(String email);
}
