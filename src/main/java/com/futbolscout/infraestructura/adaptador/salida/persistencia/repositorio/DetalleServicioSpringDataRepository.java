package com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio;

import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.DetalleServicioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetalleServicioSpringDataRepository extends JpaRepository<DetalleServicioEntity, Long> {
    List<DetalleServicioEntity> findByOrdenTrabajoId(Long ordenTrabajoId);
    void deleteByOrdenTrabajoId(Long ordenTrabajoId);
}
