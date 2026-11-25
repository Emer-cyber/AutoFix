package com.futbolscout.infraestructura.adaptador.salida.persistencia.adaptador;

import com.futbolscout.dominio.modelo.EntradaListaSeguimiento;
import com.futbolscout.dominio.puerto.salida.ListaSeguimientoRepositoryPort;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.ListaSeguimientoEntity;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador.ListaSeguimientoMapper;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio.ListaSeguimientoSpringDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ListaSeguimientoPersistenceAdapter implements ListaSeguimientoRepositoryPort {

    private final ListaSeguimientoSpringDataRepository repository;

    public ListaSeguimientoPersistenceAdapter(ListaSeguimientoSpringDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public EntradaListaSeguimiento guardar(EntradaListaSeguimiento entrada) {
        ListaSeguimientoEntity entity = ListaSeguimientoMapper.aEntidad(entrada);
        ListaSeguimientoEntity guardado = repository.save(entity);
        return ListaSeguimientoMapper.aDominio(guardado);
    }

    @Override
    public Optional<EntradaListaSeguimiento> buscarPorVisorIdYJugadorId(Long visorId, Long jugadorId) {
        return repository.findByVisorIdAndJugadorId(visorId, jugadorId).map(ListaSeguimientoMapper::aDominio);
    }

    @Override
    public List<EntradaListaSeguimiento> listarPorVisorId(Long visorId) {
        return repository.findByVisorIdOrderByFechaRegistroDesc(visorId)
                .stream()
                .map(ListaSeguimientoMapper::aDominio)
                .toList();
    }

    @Override
    public void eliminar(Long visorId, Long jugadorId) {
        repository.deleteByVisorIdAndJugadorId(visorId, jugadorId);
    }
}
