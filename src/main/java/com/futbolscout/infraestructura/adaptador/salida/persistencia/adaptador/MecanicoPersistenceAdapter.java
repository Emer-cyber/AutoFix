package com.futbolscout.infraestructura.adaptador.salida.persistencia.adaptador;

import com.futbolscout.dominio.modelo.EspecialidadMecanico;
import com.futbolscout.dominio.modelo.Mecanico;
import com.futbolscout.dominio.puerto.salida.MecanicoRepositoryPort;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.MecanicoEntity;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador.MecanicoMapper;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio.MecanicoSpringDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class MecanicoPersistenceAdapter implements MecanicoRepositoryPort {

    private final MecanicoSpringDataRepository repository;

    public MecanicoPersistenceAdapter(MecanicoSpringDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mecanico guardar(Mecanico mecanico) {
        MecanicoEntity entity = MecanicoMapper.aEntidad(mecanico);
        MecanicoEntity guardado = repository.save(entity);
        return MecanicoMapper.aDominio(guardado);
    }

    @Override
    public Optional<Mecanico> buscarPorId(Long id) {
        return repository.findById(id).map(MecanicoMapper::aDominio);
    }

    @Override
    public Optional<Mecanico> buscarPorUsuarioId(Long usuarioId) {
        return repository.findByUsuarioId(usuarioId).map(MecanicoMapper::aDominio);
    }

    @Override
    public List<Mecanico> listarTodos() {
        return repository.findAll().stream()
                .map(MecanicoMapper::aDominio)
                .toList();
    }

    @Override
    public List<Mecanico> listarActivos() {
        return repository.findByActivoTrue().stream()
                .map(MecanicoMapper::aDominio)
                .toList();
    }

    @Override
    public List<Mecanico> listarPorEspecialidad(EspecialidadMecanico especialidad) {
        return repository.findByEspecialidad(especialidad).stream()
                .map(MecanicoMapper::aDominio)
                .toList();
    }

    @Override
    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}
