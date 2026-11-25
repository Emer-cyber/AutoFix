package com.futbolscout.infraestructura.adaptador.salida.persistencia.adaptador;

import com.futbolscout.dominio.modelo.Partido;
import com.futbolscout.dominio.puerto.salida.PartidoRepositoryPort;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.PartidoEntity;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador.PartidoMapper;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio.PartidoSpringDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PartidoPersistenceAdapter implements PartidoRepositoryPort {

    private final PartidoSpringDataRepository repository;

    public PartidoPersistenceAdapter(PartidoSpringDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public Partido guardar(Partido partido) {
        PartidoEntity entity = PartidoMapper.aEntidad(partido);
        PartidoEntity guardado = repository.save(entity);
        return PartidoMapper.aDominio(guardado);
    }

    @Override
    public List<Partido> guardarTodos(List<Partido> partidos) {
        List<PartidoEntity> entities = partidos.stream().map(PartidoMapper::aEntidad).toList();
        return repository.saveAll(entities).stream().map(PartidoMapper::aDominio).toList();
    }

    @Override
    public Optional<Partido> buscarPorId(Long id) {
        return repository.findById(id).map(PartidoMapper::aDominio);
    }

    @Override
    public List<Partido> listarPorTorneoId(Long torneoId) {
        return repository.findByTorneoIdOrderByJornadaAscIdAsc(torneoId).stream().map(PartidoMapper::aDominio).toList();
    }

    @Override
    public List<Partido> listarPorTorneoIdYJornada(Long torneoId, int jornada) {
        return repository.findByTorneoIdAndJornada(torneoId, jornada).stream().map(PartidoMapper::aDominio).toList();
    }
}
