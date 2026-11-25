package com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador;

import com.futbolscout.dominio.modelo.Usuario;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.UsuarioEntity;

public class UsuarioMapper {

    public static UsuarioEntity aEntidad(Usuario dominio) {
        if (dominio == null) return null;
        return new UsuarioEntity(
                dominio.getId(),
                dominio.getUsername(),
                dominio.getPasswordHash(),
                dominio.getNombreCompleto(),
                dominio.getEmail(),
                dominio.getRol(),
                dominio.isActivo()
        );
    }

    public static Usuario aDominio(UsuarioEntity entidad) {
        if (entidad == null) return null;
        return new Usuario(
                entidad.getId(),
                entidad.getUsername(),
                entidad.getPasswordHash(),
                entidad.getNombreCompleto(),
                entidad.getEmail(),
                entidad.getRol(),
                entidad.isActivo()
        );
    }
}
