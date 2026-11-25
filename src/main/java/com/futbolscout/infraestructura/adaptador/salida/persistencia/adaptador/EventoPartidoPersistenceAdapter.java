package com.futbolscout.infraestructura.adaptador.salida.persistencia.adaptador;

import com.futbolscout.dominio.modelo.EventoPartido;
import com.futbolscout.dominio.puerto.salida.EventoPartidoRepositoryPort;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.EventoPartidoEntity;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador.EventoPartidoMapper;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio.EventoPartidoSpringDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EventoPartidoPersistenceAdapter implements EventoPartidoRepositoryPort {

    private final EventoPartidoSpringDataRepository repository;

    public EventoPartidoPersistenceAdapter(EventoPartidoSpringDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public EventoPartido guardar(EventoPartido evento) {
        EventoPartidoEntity entity = EventoPartidoMapper.aEntidad(evento);
        EventoPartidoEntity guardado = repository.save(entity);
        return EventoPartidoMapper.aDominio(guardado);
    }

    @Override
    public List<EventoPartido> listarPorPartidoId(Long partidoId) {
        return repository.findByPartidoIdOrderByMinutoAsc(partidoId)
                .stream()
                .map(EventoPartidoMapper::aDominio)
                .toList();
    }
}
