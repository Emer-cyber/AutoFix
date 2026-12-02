package com.autofixpro.infraestructura.adaptador.salida.persistencia.adaptador;

import com.autofixpro.dominio.modelo.DetalleRepuestoOT;
import com.autofixpro.dominio.modelo.DetalleServicioOT;
import com.autofixpro.dominio.modelo.EstadoOrdenTrabajo;
import com.autofixpro.dominio.modelo.OrdenTrabajo;
import com.autofixpro.dominio.puerto.salida.OrdenTrabajoRepositoryPort;
import com.autofixpro.infraestructura.adaptador.salida.persistencia.entidad.DetalleRepuestoEntity;
import com.autofixpro.infraestructura.adaptador.salida.persistencia.entidad.DetalleServicioEntity;
import com.autofixpro.infraestructura.adaptador.salida.persistencia.entidad.OrdenTrabajoEntity;
import com.autofixpro.infraestructura.adaptador.salida.persistencia.mapeador.OrdenTrabajoMapper;
import com.autofixpro.infraestructura.adaptador.salida.persistencia.repositorio.DetalleRepuestoSpringDataRepository;
import com.autofixpro.infraestructura.adaptador.salida.persistencia.repositorio.DetalleServicioSpringDataRepository;
import com.autofixpro.infraestructura.adaptador.salida.persistencia.repositorio.OrdenTrabajoSpringDataRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
public class OrdenTrabajoPersistenceAdapter implements OrdenTrabajoRepositoryPort {

    private final OrdenTrabajoSpringDataRepository repository;
    private final DetalleServicioSpringDataRepository detalleServicioRepository;
    private final DetalleRepuestoSpringDataRepository detalleRepuestoRepository;

    public OrdenTrabajoPersistenceAdapter(OrdenTrabajoSpringDataRepository repository,
                                         DetalleServicioSpringDataRepository detalleServicioRepository,
                                         DetalleRepuestoSpringDataRepository detalleRepuestoRepository) {
        this.repository = repository;
        this.detalleServicioRepository = detalleServicioRepository;
        this.detalleRepuestoRepository = detalleRepuestoRepository;
    }

    private OrdenTrabajo hidratar(OrdenTrabajoEntity entity) {
        if (entity == null) return null;
        List<DetalleServicioEntity> servicios = detalleServicioRepository.findByOrdenTrabajoId(entity.getId());
        List<DetalleRepuestoEntity> repuestos = detalleRepuestoRepository.findByOrdenTrabajoId(entity.getId());
        return OrdenTrabajoMapper.aDominioCompleto(entity, servicios, repuestos);
    }

    @Transactional
    @Override
    public OrdenTrabajo guardar(OrdenTrabajo dominio) {
        dominio.recalcularTotales();
        OrdenTrabajoEntity entity = OrdenTrabajoMapper.aEntidad(dominio);
        OrdenTrabajoEntity guardado = repository.save(entity);

        if (dominio.getId() != null) {
            detalleServicioRepository.deleteByOrdenTrabajoId(guardado.getId());
            detalleRepuestoRepository.deleteByOrdenTrabajoId(guardado.getId());
        }

        if (dominio.getServicios() != null) {
            for (DetalleServicioOT s : dominio.getServicios()) {
                s.setOrdenTrabajoId(guardado.getId());
                detalleServicioRepository.save(OrdenTrabajoMapper.servicioAEntidad(s));
            }
        }

        if (dominio.getRepuestosUsados() != null) {
            for (DetalleRepuestoOT r : dominio.getRepuestosUsados()) {
                r.setOrdenTrabajoId(guardado.getId());
                detalleRepuestoRepository.save(OrdenTrabajoMapper.repuestoAEntidad(r));
            }
        }

        return hidratar(guardado);
    }

    @Override
    public Optional<OrdenTrabajo> buscarPorId(Long id) {
        return repository.findById(id).map(this::hidratar);
    }

    @Override
    public Optional<OrdenTrabajo> buscarPorCodigoOT(String codigoOT) {
        return repository.findByCodigoOT(codigoOT).map(this::hidratar);
    }

    @Override
    public List<OrdenTrabajo> listarPorVehiculo(Long vehiculoId) {
        return repository.findByVehiculoId(vehiculoId).stream()
                .map(this::hidratar)
                .toList();
    }

    @Override
    public List<OrdenTrabajo> listarPorPlaca(String placa) {
        return repository.findByPlacaVehiculoIgnoreCase(placa).stream()
                .map(this::hidratar)
                .toList();
    }

    @Override
    public List<OrdenTrabajo> listarPorMecanico(Long mecanicoId) {
        return repository.findByMecanicoId(mecanicoId).stream()
                .map(this::hidratar)
                .toList();
    }

    @Override
    public List<OrdenTrabajo> listarPorEstado(EstadoOrdenTrabajo estado) {
        return repository.findByEstado(estado).stream()
                .map(this::hidratar)
                .toList();
    }

    @Override
    public List<OrdenTrabajo> listarTodas() {
        return repository.findAll().stream()
                .map(this::hidratar)
                .toList();
    }

    @Override
    public long contarPorEstado(EstadoOrdenTrabajo estado) {
        return repository.countByEstado(estado);
    }

    @Transactional
    @Override
    public void eliminar(Long id) {
        detalleServicioRepository.deleteByOrdenTrabajoId(id);
        detalleRepuestoRepository.deleteByOrdenTrabajoId(id);
        repository.deleteById(id);
    }
}
