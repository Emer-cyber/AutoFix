package com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio;

import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.DetalleRepuestoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetalleRepuestoSpringDataRepository extends JpaRepository<DetalleRepuestoEntity, Long> {
    List<DetalleRepuestoEntity> findByOrdenTrabajoId(Long ordenTrabajoId);
    void deleteByOrdenTrabajoId(Long ordenTrabajoId);
}
