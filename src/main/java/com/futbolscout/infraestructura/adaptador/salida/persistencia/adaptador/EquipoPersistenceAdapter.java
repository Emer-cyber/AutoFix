package com.futbolscout.infraestructura.adaptador.salida.persistencia.adaptador;

import com.futbolscout.dominio.modelo.Equipo;
import com.futbolscout.dominio.puerto.salida.EquipoRepositoryPort;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.EquipoEntity;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador.EquipoMapper;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio.EquipoSpringDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class EquipoPersistenceAdapter implements EquipoRepositoryPort {

    private final EquipoSpringDataRepository repository;

    public EquipoPersistenceAdapter(EquipoSpringDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public Equipo guardar(Equipo equipo) {
        EquipoEntity entity = EquipoMapper.aEntidad(equipo);
        EquipoEntity guardado = repository.save(entity);
        return EquipoMapper.aDominio(guardado);
    }

    @Override
    public Optional<Equipo> buscarPorId(Long id) {
        return repository.findById(id).map(EquipoMapper::aDominio);
    }

    @Override
    public List<Equipo> listarTodos() {
        return repository.findAll().stream().map(EquipoMapper::aDominio).toList();
    }

    @Override
    public List<Equipo> listarPorIds(List<Long> ids) {
        return repository.findByIdIn(ids).stream().map(EquipoMapper::aDominio).toList();
    }
}
