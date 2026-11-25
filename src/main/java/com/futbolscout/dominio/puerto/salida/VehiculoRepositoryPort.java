package com.futbolscout.dominio.puerto.salida;

import com.futbolscout.dominio.modelo.Vehiculo;
import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida para la persistencia de Vehículos.
 */
public interface VehiculoRepositoryPort {
    Vehiculo guardar(Vehiculo vehiculo);
    Optional<Vehiculo> buscarPorId(Long id);
    Optional<Vehiculo> buscarPorPlaca(String placa);
    List<Vehiculo> listarPorCliente(Long clienteId);
    List<Vehiculo> listarTodos();
    boolean existePorPlaca(String placa);
    void eliminar(Long id);
}
