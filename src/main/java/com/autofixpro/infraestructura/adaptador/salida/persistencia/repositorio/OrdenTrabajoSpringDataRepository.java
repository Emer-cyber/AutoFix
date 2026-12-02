package com.autofixpro.infraestructura.adaptador.salida.persistencia.repositorio;

import com.autofixpro.dominio.modelo.EstadoOrdenTrabajo;
import com.autofixpro.infraestructura.adaptador.salida.persistencia.entidad.OrdenTrabajoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrdenTrabajoSpringDataRepository extends JpaRepository<OrdenTrabajoEntity, Long> {
    @Override
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.Optional<OrdenTrabajoEntity> findById(Long id);

    Optional<OrdenTrabajoEntity> findByCodigoOT(String codigoOT);
    List<OrdenTrabajoEntity> findByVehiculoId(Long vehiculoId);
    List<OrdenTrabajoEntity> findByPlacaVehiculoIgnoreCase(String placaVehiculo);
    List<OrdenTrabajoEntity> findByMecanicoId(Long mecanicoId);
    List<OrdenTrabajoEntity> findByEstado(EstadoOrdenTrabajo estado);
    long countByEstado(EstadoOrdenTrabajo estado);
}
