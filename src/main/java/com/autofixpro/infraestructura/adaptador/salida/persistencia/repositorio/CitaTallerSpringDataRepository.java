package com.autofixpro.infraestructura.adaptador.salida.persistencia.repositorio;

import com.autofixpro.dominio.modelo.EstadoCita;
import com.autofixpro.infraestructura.adaptador.salida.persistencia.entidad.CitaTallerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CitaTallerSpringDataRepository extends JpaRepository<CitaTallerEntity, Long> {
    @Override
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.Optional<CitaTallerEntity> findById(Long id);

    Optional<CitaTallerEntity> findByCodigoTicketIgnoreCase(String codigoTicket);
    List<CitaTallerEntity> findByPlacaIgnoreCaseOrderByFechaSolicitudDesc(String placa);
    List<CitaTallerEntity> findByEstadoOrderByFechaSolicitudDesc(EstadoCita estado);
    List<CitaTallerEntity> findAllByOrderByFechaSolicitudDesc();
}
