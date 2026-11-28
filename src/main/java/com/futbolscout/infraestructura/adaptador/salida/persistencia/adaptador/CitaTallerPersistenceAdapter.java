package com.futbolscout.infraestructura.adaptador.salida.persistencia.adaptador;

import com.futbolscout.dominio.modelo.CitaTaller;
import com.futbolscout.dominio.modelo.EstadoCita;
import com.futbolscout.dominio.puerto.salida.CitaTallerRepositoryPort;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.CitaTallerEntity;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador.CitaTallerMapper;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio.CitaTallerSpringDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class CitaTallerPersistenceAdapter implements CitaTallerRepositoryPort {

    private final CitaTallerSpringDataRepository repository;

    public CitaTallerPersistenceAdapter(CitaTallerSpringDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public CitaTaller guardar(CitaTaller cita) {
        CitaTallerEntity entity = CitaTallerMapper.aEntidad(cita);
        CitaTallerEntity guardado = repository.save(entity);
        return CitaTallerMapper.aDominio(guardado);
    }

    @Override
    public Optional<CitaTaller> buscarPorId(Long id) {
        return repository.findById(id).map(CitaTallerMapper::aDominio);
    }

    @Override
    public Optional<CitaTaller> buscarPorCodigoTicket(String codigoTicket) {
        return repository.findByCodigoTicketIgnoreCase(codigoTicket).map(CitaTallerMapper::aDominio);
    }

    @Override
    public List<CitaTaller> listarPorPlaca(String placa) {
        return repository.findByPlacaIgnoreCaseOrderByFechaSolicitudDesc(placa).stream()
                .map(CitaTallerMapper::aDominio)
                .toList();
    }

    @Override
    public List<CitaTaller> listarPorEstado(EstadoCita estado) {
        return repository.findByEstadoOrderByFechaSolicitudDesc(estado).stream()
                .map(CitaTallerMapper::aDominio)
                .toList();
    }

    @Override
    public List<CitaTaller> listarTodas() {
        return repository.findAllByOrderByFechaSolicitudDesc().stream()
                .map(CitaTallerMapper::aDominio)
                .toList();
    }
}
