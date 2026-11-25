package com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio;

import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.ListaSeguimientoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ListaSeguimientoSpringDataRepository extends JpaRepository<ListaSeguimientoEntity, Long> {
    Optional<ListaSeguimientoEntity> findByVisorIdAndJugadorId(Long visorId, Long jugadorId);
    List<ListaSeguimientoEntity> findByVisorIdOrderByFechaRegistroDesc(Long visorId);
    void deleteByVisorIdAndJugadorId(Long visorId, Long jugadorId);
}
