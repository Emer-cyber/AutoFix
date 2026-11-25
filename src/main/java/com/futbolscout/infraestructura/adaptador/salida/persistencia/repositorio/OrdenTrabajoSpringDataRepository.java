package com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio;

import com.futbolscout.dominio.modelo.EstadoOrdenTrabajo;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.OrdenTrabajoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrdenTrabajoSpringDataRepository extends JpaRepository<OrdenTrabajoEntity, Long> {
    Optional<OrdenTrabajoEntity> findByCodigoOT(String codigoOT);
    List<OrdenTrabajoEntity> findByVehiculoId(Long vehiculoId);
    List<OrdenTrabajoEntity> findByPlacaVehiculoIgnoreCase(String placaVehiculo);
    List<OrdenTrabajoEntity> findByMecanicoId(Long mecanicoId);
    List<OrdenTrabajoEntity> findByEstado(EstadoOrdenTrabajo estado);
    long countByEstado(EstadoOrdenTrabajo estado);
}
