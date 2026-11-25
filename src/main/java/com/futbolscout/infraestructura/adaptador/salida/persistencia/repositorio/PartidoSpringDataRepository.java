package com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio;

import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.PartidoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PartidoSpringDataRepository extends JpaRepository<PartidoEntity, Long> {
    List<PartidoEntity> findByTorneoIdOrderByJornadaAscIdAsc(Long torneoId);
    List<PartidoEntity> findByTorneoIdAndJornada(Long torneoId, int jornada);
}
