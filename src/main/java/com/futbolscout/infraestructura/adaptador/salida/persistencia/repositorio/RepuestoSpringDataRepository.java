package com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio;

import com.futbolscout.dominio.modelo.CategoriaRepuesto;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.RepuestoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepuestoSpringDataRepository extends JpaRepository<RepuestoEntity, Long> {
    Optional<RepuestoEntity> findByCodigoOEMIgnoreCase(String codigoOEM);
    List<RepuestoEntity> findByCategoria(CategoriaRepuesto categoria);

    @Query("SELECT r FROM RepuestoEntity r WHERE r.stock <= r.stockMinimo")
    List<RepuestoEntity> findBajoStock();

    List<RepuestoEntity> findByNombreContainingIgnoreCase(String termino);
}
