package com.autofixpro.infraestructura.adaptador.salida.persistencia.repositorio;

import com.autofixpro.infraestructura.adaptador.salida.persistencia.entidad.MovimientoInventarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventarioEntity, Long> {
    List<MovimientoInventarioEntity> findTop200ByRepuestoIdOrderByFechaDescIdDesc(Long repuestoId);
}
