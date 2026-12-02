package com.autofixpro.aplicacion.servicio;

import com.autofixpro.dominio.excepcion.RecursoNoEncontradoExcepcion;
import com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion;
import com.autofixpro.dominio.modelo.Vehiculo;
import com.autofixpro.dominio.puerto.entrada.VehiculoUseCase;
import com.autofixpro.dominio.puerto.salida.ClienteRepositoryPort;
import com.autofixpro.dominio.puerto.salida.VehiculoRepositoryPort;

import java.util.List;

/**
 * Servicio de aplicación para la gestión de vehículos automotores.
 */
public class VehiculoService implements VehiculoUseCase {

    private final VehiculoRepositoryPort vehiculoRepository;
    private final ClienteRepositoryPort clienteRepository;

    public VehiculoService(VehiculoRepositoryPort vehiculoRepository, ClienteRepositoryPort clienteRepository) {
        this.vehiculoRepository = vehiculoRepository;
        this.clienteRepository = clienteRepository;
    }

    @Override
    public Vehiculo registrarCompleto(String placa, String marca, String modelo, Integer anio, String color, Integer kilometraje, String numeroVin, Long clienteId, String combustible) {
        Vehiculo vehiculo = registrarVehiculo(placa, marca, modelo, anio, color, kilometraje, numeroVin, clienteId);
        vehiculo.setCombustible(combustible);
        return vehiculoRepository.guardar(vehiculo);
    }
    @Override
    public Vehiculo actualizarCompleto(Long id, String marca, String modelo, Integer anio, String color, Integer kilometraje, String numeroVin, String combustible) {
        Vehiculo vehiculo = actualizarVehiculo(id, marca, modelo, anio, color, kilometraje, numeroVin);
        vehiculo.setCombustible(combustible);
        return vehiculoRepository.guardar(vehiculo);
    }
    private void validarAnio(Integer anio) {
        if (anio != null && (anio < 1900 || anio > java.time.LocalDate.now().getYear() + 1))
            throw new ReglaNegocioExcepcion("El año del vehículo no es válido");
    }

    @Override
    public Vehiculo actualizarCombustible(Long id, String combustible) {
        Vehiculo vehiculo = obtenerPorId(id);
        vehiculo.setCombustible(combustible);
        return vehiculoRepository.guardar(vehiculo);
    }

    @Override
    public Vehiculo registrarVehiculo(String placa, String marca, String modelo, Integer anio, String color, Integer kilometraje, String numeroVin, Long clienteId) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("La placa del vehículo es obligatoria");
        }
        String placaLimpia = placa.trim().toUpperCase();
        if (!placaLimpia.matches("[A-Z0-9]{3}-[A-Z0-9]{3,4}")) throw new ReglaNegocioExcepcion("Use una placa con formato ABC-123 o ABC-1234");
        validarAnio(anio);
        if (vehiculoRepository.existePorPlaca(placaLimpia)) {
            throw new ReglaNegocioExcepcion("Ya existe un vehículo registrado con la placa: " + placaLimpia);
        }
        if (marca == null || marca.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("La marca del vehículo es obligatoria");
        }
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("El modelo del vehículo es obligatorio");
        }
        if (clienteId == null) {
            throw new ReglaNegocioExcepcion("El ID del cliente propietario es obligatorio");
        }
        clienteRepository.buscarPorId(clienteId)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("No se puede registrar el vehículo: Cliente no encontrado con ID " + clienteId));

        if (kilometraje != null && kilometraje < 0) {
            throw new ReglaNegocioExcepcion("El kilometraje no puede ser negativo");
        }

        Vehiculo vehiculo = new Vehiculo(null, placaLimpia, marca.trim(), modelo.trim(), anio, color, kilometraje != null ? kilometraje : 0, numeroVin, clienteId);
        return vehiculoRepository.guardar(vehiculo);
    }

    @Override
    public Vehiculo actualizarVehiculo(Long id, String marca, String modelo, Integer anio, String color, Integer kilometraje, String numeroVin) {
        Vehiculo vehiculo = obtenerPorId(id);
        validarAnio(anio);
        if (marca != null && !marca.trim().isEmpty()) {
            vehiculo.setMarca(marca.trim());
        }
        if (modelo != null && !modelo.trim().isEmpty()) {
            vehiculo.setModelo(modelo.trim());
        }
        if (anio != null) {
            vehiculo.setAnio(anio);
        }
        if (color != null && !color.trim().isEmpty()) {
            vehiculo.setColor(color.trim());
        }
        if (kilometraje != null) {
            vehiculo.setKilometraje(kilometraje);
        }
        if (numeroVin != null && !numeroVin.trim().isEmpty()) {
            vehiculo.setNumeroVin(numeroVin.trim());
        }
        return vehiculoRepository.guardar(vehiculo);
    }

    @Override
    public Vehiculo actualizarKilometraje(Long id, Integer nuevoKilometraje) {
        Vehiculo vehiculo = obtenerPorId(id);
        if (nuevoKilometraje == null || nuevoKilometraje < 0) {
            throw new ReglaNegocioExcepcion("El nuevo kilometraje debe ser un valor válido mayor o igual a cero");
        }
        if (vehiculo.getKilometraje() != null && nuevoKilometraje < vehiculo.getKilometraje()) {
            throw new ReglaNegocioExcepcion("El nuevo kilometraje (" + nuevoKilometraje + ") no puede ser menor al kilometraje registrado anteriormente (" + vehiculo.getKilometraje() + ")");
        }
        vehiculo.setKilometraje(nuevoKilometraje);
        return vehiculoRepository.guardar(vehiculo);
    }

    @Override
    public Vehiculo obtenerPorId(Long id) {
        return vehiculoRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Vehículo no encontrado con ID: " + id));
    }

    @Override
    public Vehiculo buscarPorPlaca(String placa) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("La placa de búsqueda no puede estar vacía");
        }
        return vehiculoRepository.buscarPorPlaca(placa.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Vehículo no encontrado con la placa: " + placa.trim().toUpperCase()));
    }

    @Override
    public List<Vehiculo> listarPorCliente(Long clienteId) {
        return vehiculoRepository.listarPorCliente(clienteId);
    }

    @Override
    public List<Vehiculo> listarTodos() {
        return vehiculoRepository.listarTodos();
    }
}
