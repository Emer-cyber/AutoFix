package com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio;

import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.EquipoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipoSpringDataRepository extends JpaRepository<EquipoEntity, Long> {
    List<EquipoEntity> findByIdIn(List<Long> ids);
}
