package com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio;

import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.VehiculoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehiculoSpringDataRepository extends JpaRepository<VehiculoEntity, Long> {
    Optional<VehiculoEntity> findByPlacaIgnoreCase(String placa);
    List<VehiculoEntity> findByClienteId(Long clienteId);
    boolean existsByPlacaIgnoreCase(String placa);
}
