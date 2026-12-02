package com.autofixpro.infraestructura.adaptador.salida.persistencia.repositorio;

import com.autofixpro.dominio.modelo.CategoriaRepuesto;
import com.autofixpro.infraestructura.adaptador.salida.persistencia.entidad.RepuestoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepuestoSpringDataRepository extends JpaRepository<RepuestoEntity, Long> {
    @Override
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.Optional<RepuestoEntity> findById(Long id);

    Optional<RepuestoEntity> findByCodigoOEMIgnoreCase(String codigoOEM);
    List<RepuestoEntity> findByCategoria(CategoriaRepuesto categoria);

    @Query("SELECT r FROM RepuestoEntity r WHERE r.stock <= r.stockMinimo")
    List<RepuestoEntity> findBajoStock();

    List<RepuestoEntity> findByNombreContainingIgnoreCase(String termino);
}
