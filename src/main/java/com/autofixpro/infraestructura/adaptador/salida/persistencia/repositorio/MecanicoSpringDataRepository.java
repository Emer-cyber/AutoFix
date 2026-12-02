package com.autofixpro.infraestructura.adaptador.salida.persistencia.repositorio;

import com.autofixpro.dominio.modelo.EspecialidadMecanico;
import com.autofixpro.infraestructura.adaptador.salida.persistencia.entidad.MecanicoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MecanicoSpringDataRepository extends JpaRepository<MecanicoEntity, Long> {
    Optional<MecanicoEntity> findByUsuarioId(Long usuarioId);
    List<MecanicoEntity> findByActivoTrue();
    List<MecanicoEntity> findByEspecialidad(EspecialidadMecanico especialidad);
}
