package com.futbolscout.infraestructura.adaptador.salida.persistencia.adaptador;

import com.futbolscout.dominio.modelo.Cliente;
import com.futbolscout.dominio.puerto.salida.ClienteRepositoryPort;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.ClienteEntity;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador.ClienteMapper;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio.ClienteSpringDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ClientePersistenceAdapter implements ClienteRepositoryPort {

    private final ClienteSpringDataRepository repository;

    public ClientePersistenceAdapter(ClienteSpringDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public Cliente guardar(Cliente cliente) {
        ClienteEntity entity = ClienteMapper.aEntidad(cliente);
        ClienteEntity guardado = repository.save(entity);
        return ClienteMapper.aDominio(guardado);
    }

    @Override
    public Optional<Cliente> buscarPorId(Long id) {
        return repository.findById(id).map(ClienteMapper::aDominio);
    }

    @Override
    public Optional<Cliente> buscarPorDniRuc(String dniRuc) {
        return repository.findByDniRuc(dniRuc).map(ClienteMapper::aDominio);
    }

    @Override
    public List<Cliente> listarTodos() {
        return repository.findAll().stream()
                .map(ClienteMapper::aDominio)
                .toList();
    }

    @Override
    public boolean existePorDniRuc(String dniRuc) {
        return repository.existsByDniRuc(dniRuc);
    }

    @Override
    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}
