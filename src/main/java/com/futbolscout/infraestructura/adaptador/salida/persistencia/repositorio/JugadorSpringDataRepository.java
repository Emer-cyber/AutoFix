package com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio;

import com.futbolscout.dominio.modelo.PosicionJugador;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.JugadorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JugadorSpringDataRepository extends JpaRepository<JugadorEntity, Long> {

    List<JugadorEntity> findByEquipoId(Long equipoId);

    @Query("SELECT j FROM JugadorEntity j WHERE " +
           "(:posicion IS NULL OR j.posicion = :posicion) AND " +
           "(:edadMin IS NULL OR j.edad >= :edadMin) AND " +
           "(:edadMax IS NULL OR j.edad <= :edadMax) AND " +
           "(:golesMin IS NULL OR j.goles >= :golesMin) " +
           "ORDER BY j.goles DESC, j.asistencias DESC")
    List<JugadorEntity> filtrarTalentos(@Param("posicion") PosicionJugador posicion,
                                        @Param("edadMin") Integer edadMin,
                                        @Param("edadMax") Integer edadMax,
                                        @Param("golesMin") Integer golesMin);
}
