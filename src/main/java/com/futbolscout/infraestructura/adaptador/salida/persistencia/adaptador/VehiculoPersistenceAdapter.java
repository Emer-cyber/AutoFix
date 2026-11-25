package com.futbolscout.infraestructura.adaptador.salida.persistencia.adaptador;

import com.futbolscout.dominio.modelo.Vehiculo;
import com.futbolscout.dominio.puerto.salida.VehiculoRepositoryPort;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.VehiculoEntity;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador.VehiculoMapper;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio.VehiculoSpringDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class VehiculoPersistenceAdapter implements VehiculoRepositoryPort {

    private final VehiculoSpringDataRepository repository;

    public VehiculoPersistenceAdapter(VehiculoSpringDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public Vehiculo guardar(Vehiculo vehiculo) {
        VehiculoEntity entity = VehiculoMapper.aEntidad(vehiculo);
        VehiculoEntity guardado = repository.save(entity);
        return VehiculoMapper.aDominio(guardado);
    }

    @Override
    public Optional<Vehiculo> buscarPorId(Long id) {
        return repository.findById(id).map(VehiculoMapper::aDominio);
    }

    @Override
    public Optional<Vehiculo> buscarPorPlaca(String placa) {
        return repository.findByPlacaIgnoreCase(placa).map(VehiculoMapper::aDominio);
    }

    @Override
    public List<Vehiculo> listarPorCliente(Long clienteId) {
        return repository.findByClienteId(clienteId).stream()
                .map(VehiculoMapper::aDominio)
                .toList();
    }

    @Override
    public List<Vehiculo> listarTodos() {
        return repository.findAll().stream()
                .map(VehiculoMapper::aDominio)
                .toList();
    }

    @Override
    public boolean existePorPlaca(String placa) {
        return repository.existsByPlacaIgnoreCase(placa);
    }

    @Override
    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}
