package com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio;

import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.ClienteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteSpringDataRepository extends JpaRepository<ClienteEntity, Long> {
    Optional<ClienteEntity> findByDniRuc(String dniRuc);
    boolean existsByDniRuc(String dniRuc);
}
