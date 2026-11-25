package com.futbolscout.infraestructura.adaptador.salida.persistencia.adaptador;

import com.futbolscout.dominio.modelo.Jugador;
import com.futbolscout.dominio.modelo.PosicionJugador;
import com.futbolscout.dominio.puerto.salida.JugadorRepositoryPort;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.JugadorEntity;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador.JugadorMapper;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio.JugadorSpringDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class JugadorPersistenceAdapter implements JugadorRepositoryPort {

    private final JugadorSpringDataRepository repository;

    public JugadorPersistenceAdapter(JugadorSpringDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public Jugador guardar(Jugador jugador) {
        JugadorEntity entity = JugadorMapper.aEntidad(jugador);
        JugadorEntity guardado = repository.save(entity);
        return JugadorMapper.aDominio(guardado);
    }

    @Override
    public Optional<Jugador> buscarPorId(Long id) {
        return repository.findById(id).map(JugadorMapper::aDominio);
    }

    @Override
    public List<Jugador> listarTodos() {
        return repository.findAll().stream().map(JugadorMapper::aDominio).toList();
    }

    @Override
    public List<Jugador> listarPorEquipoId(Long equipoId) {
        return repository.findByEquipoId(equipoId).stream().map(JugadorMapper::aDominio).toList();
    }

    @Override
    public List<Jugador> filtrar(PosicionJugador posicion, Integer edadMinima, Integer edadMaxima, Integer golesMinimos) {
        return repository.filtrarTalentos(posicion, edadMinima, edadMaxima, golesMinimos)
                .stream()
                .map(JugadorMapper::aDominio)
                .toList();
    }
}
