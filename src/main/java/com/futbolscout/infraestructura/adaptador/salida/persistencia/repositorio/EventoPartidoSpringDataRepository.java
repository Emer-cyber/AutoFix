package com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio;

import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.EventoPartidoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventoPartidoSpringDataRepository extends JpaRepository<EventoPartidoEntity, Long> {
    List<EventoPartidoEntity> findByPartidoIdOrderByMinutoAsc(Long partidoId);
}
