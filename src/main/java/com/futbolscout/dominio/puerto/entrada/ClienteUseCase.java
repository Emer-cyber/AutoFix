package com.futbolscout.dominio.puerto.entrada;

import com.futbolscout.dominio.modelo.Cliente;
import java.util.List;

/**
 * Caso de uso para la administración de clientes y propietarios.
 */
public interface ClienteUseCase {
    Cliente registrarCliente(String dniRuc, String nombre, String apellido, String telefono, String email, String direccion);
    Cliente actualizarCliente(Long id, String dniRuc, String nombre, String apellido, String telefono, String email, String direccion);
    Cliente obtenerPorId(Long id);
    Cliente obtenerPorDniRuc(String dniRuc);
    List<Cliente> listarTodos();
}
