package com.futbolscout.dominio.puerto.entrada;

import com.futbolscout.dominio.modelo.Rol;
import com.futbolscout.dominio.modelo.Usuario;

public interface AutenticacionUseCase {
    Usuario registrarUsuario(String username, String password, String nombreCompleto, String email, Rol rol);
    String autenticarYGenerarToken(String username, String password);
    Usuario obtenerUsuarioPorUsername(String username);
}
