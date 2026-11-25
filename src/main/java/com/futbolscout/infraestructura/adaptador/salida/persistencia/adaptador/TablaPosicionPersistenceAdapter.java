package com.futbolscout.infraestructura.adaptador.salida.persistencia.adaptador;

import com.futbolscout.dominio.modelo.EntradaTablaPosicion;
import com.futbolscout.dominio.puerto.salida.TablaPosicionRepositoryPort;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.TablaPosicionEntity;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador.TablaPosicionMapper;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio.TablaPosicionSpringDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class TablaPosicionPersistenceAdapter implements TablaPosicionRepositoryPort {

    private final TablaPosicionSpringDataRepository repository;

    public TablaPosicionPersistenceAdapter(TablaPosicionSpringDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public EntradaTablaPosicion guardar(EntradaTablaPosicion entrada) {
        TablaPosicionEntity entity = TablaPosicionMapper.aEntidad(entrada);
        TablaPosicionEntity guardado = repository.save(entity);
        return TablaPosicionMapper.aDominio(guardado);
    }

    @Override
    public List<EntradaTablaPosicion> guardarTodas(List<EntradaTablaPosicion> entradas) {
        List<TablaPosicionEntity> entities = entradas.stream().map(TablaPosicionMapper::aEntidad).toList();
        return repository.saveAll(entities).stream().map(TablaPosicionMapper::aDominio).toList();
    }

    @Override
    public List<EntradaTablaPosicion> listarPorTorneoIdOrdenado(Long torneoId) {
        return repository.findByTorneoIdOrderByPuntosDescDiferenciaGolesDescGolesAFavorDesc(torneoId)
                .stream()
                .map(TablaPosicionMapper::aDominio)
                .toList();
    }

    @Override
    public Optional<EntradaTablaPosicion> buscarPorTorneoIdYEquipoId(Long torneoId, Long equipoId) {
        return repository.findByTorneoIdAndEquipoId(torneoId, equipoId).map(TablaPosicionMapper::aDominio);
    }

    @Override
    public void eliminarPorTorneoId(Long torneoId) {
        repository.deleteByTorneoId(torneoId);
    }
}
