package com.autofixpro.infraestructura.adaptador.salida.persistencia.repositorio;

import com.autofixpro.infraestructura.adaptador.salida.persistencia.entidad.VehiculoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehiculoSpringDataRepository extends JpaRepository<VehiculoEntity, Long> {
    @Override
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.Optional<VehiculoEntity> findById(Long id);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    Optional<VehiculoEntity> findByPlacaIgnoreCase(String placa);
    List<VehiculoEntity> findByClienteId(Long clienteId);
    boolean existsByPlacaIgnoreCase(String placa);
}
