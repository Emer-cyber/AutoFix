package com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio;

import com.futbolscout.dominio.modelo.EstadoCita;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.CitaTallerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CitaTallerSpringDataRepository extends JpaRepository<CitaTallerEntity, Long> {
    Optional<CitaTallerEntity> findByCodigoTicketIgnoreCase(String codigoTicket);
    List<CitaTallerEntity> findByPlacaIgnoreCaseOrderByFechaSolicitudDesc(String placa);
    List<CitaTallerEntity> findByEstadoOrderByFechaSolicitudDesc(EstadoCita estado);
    List<CitaTallerEntity> findAllByOrderByFechaSolicitudDesc();
}
