package com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio;

import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.TablaPosicionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TablaPosicionSpringDataRepository extends JpaRepository<TablaPosicionEntity, Long> {
    List<TablaPosicionEntity> findByTorneoIdOrderByPuntosDescDiferenciaGolesDescGolesAFavorDesc(Long torneoId);
    Optional<TablaPosicionEntity> findByTorneoIdAndEquipoId(Long torneoId, Long equipoId);
    void deleteByTorneoId(Long torneoId);
}
