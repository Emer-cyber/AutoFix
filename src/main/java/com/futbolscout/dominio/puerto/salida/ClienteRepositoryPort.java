package com.futbolscout.dominio.puerto.salida;

import com.futbolscout.dominio.modelo.Cliente;
import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida para la persistencia de Clientes.
 */
public interface ClienteRepositoryPort {
    Cliente guardar(Cliente cliente);
    Optional<Cliente> buscarPorId(Long id);
    Optional<Cliente> buscarPorDniRuc(String dniRuc);
    List<Cliente> listarTodos();
    boolean existePorDniRuc(String dniRuc);
    void eliminar(Long id);
}
