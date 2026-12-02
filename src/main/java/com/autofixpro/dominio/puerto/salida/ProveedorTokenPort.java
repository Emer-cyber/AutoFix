package com.autofixpro.dominio.puerto.salida;

import com.autofixpro.dominio.modelo.Usuario;

public interface ProveedorTokenPort {
    String generarToken(Usuario usuario);
    String extraerUsername(String token);
    boolean validarToken(String token, Usuario usuario);
}
