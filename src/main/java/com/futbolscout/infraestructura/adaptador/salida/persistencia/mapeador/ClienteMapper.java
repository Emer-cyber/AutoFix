package com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador;

import com.futbolscout.dominio.modelo.Cliente;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.ClienteEntity;

public class ClienteMapper {

    public static ClienteEntity aEntidad(Cliente dominio) {
        if (dominio == null) return null;
        return new ClienteEntity(
                dominio.getId(),
                dominio.getDniRuc(),
                dominio.getNombre(),
                dominio.getApellido(),
                dominio.getTelefono(),
                dominio.getEmail(),
                dominio.getDireccion()
        );
    }

    public static Cliente aDominio(ClienteEntity entidad) {
        if (entidad == null) return null;
        return new Cliente(
                entidad.getId(),
                entidad.getDniRuc(),
                entidad.getNombre(),
                entidad.getApellido(),
                entidad.getTelefono(),
                entidad.getEmail(),
                entidad.getDireccion()
        );
    }
}
