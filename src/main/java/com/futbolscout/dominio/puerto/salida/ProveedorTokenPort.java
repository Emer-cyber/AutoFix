package com.futbolscout.dominio.puerto.salida;

import com.futbolscout.dominio.modelo.Usuario;

public interface ProveedorTokenPort {
    String generarToken(Usuario usuario);
    String extraerUsername(String token);
    boolean validarToken(String token, Usuario usuario);
}
