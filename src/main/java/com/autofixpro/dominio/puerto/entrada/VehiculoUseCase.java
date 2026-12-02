package com.autofixpro.dominio.puerto.entrada;

import com.autofixpro.dominio.modelo.Vehiculo;
import java.util.List;

/**
 * Caso de uso para la administración y búsqueda de vehículos.
 */
public interface VehiculoUseCase {
    Vehiculo registrarCompleto(String placa, String marca, String modelo, Integer anio, String color, Integer kilometraje, String numeroVin, Long clienteId, String combustible);
    Vehiculo actualizarCompleto(Long id, String marca, String modelo, Integer anio, String color, Integer kilometraje, String numeroVin, String combustible);
    Vehiculo actualizarCombustible(Long id, String combustible);
    Vehiculo registrarVehiculo(String placa, String marca, String modelo, Integer anio, String color, Integer kilometraje, String numeroVin, Long clienteId);
    Vehiculo actualizarVehiculo(Long id, String marca, String modelo, Integer anio, String color, Integer kilometraje, String numeroVin);
    Vehiculo actualizarKilometraje(Long id, Integer nuevoKilometraje);
    Vehiculo obtenerPorId(Long id);
    Vehiculo buscarPorPlaca(String placa);
    List<Vehiculo> listarPorCliente(Long clienteId);
    List<Vehiculo> listarTodos();
}
