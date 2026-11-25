package com.futbolscout.infraestructura.adaptador.salida.persistencia.adaptador;

import com.futbolscout.dominio.modelo.Torneo;
import com.futbolscout.dominio.puerto.salida.TorneoRepositoryPort;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.TorneoEntity;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador.TorneoMapper;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio.TorneoSpringDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class TorneoPersistenceAdapter implements TorneoRepositoryPort {

    private final TorneoSpringDataRepository repository;

    public TorneoPersistenceAdapter(TorneoSpringDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public Torneo guardar(Torneo torneo) {
        TorneoEntity entity = TorneoMapper.aEntidad(torneo);
        TorneoEntity guardado = repository.save(entity);
        return TorneoMapper.aDominio(guardado);
    }

    @Override
    public Optional<Torneo> buscarPorId(Long id) {
        return repository.findById(id).map(TorneoMapper::aDominio);
    }

    @Override
    public List<Torneo> listarTodos() {
        return repository.findAll().stream().map(TorneoMapper::aDominio).toList();
    }

    @Override
    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}
