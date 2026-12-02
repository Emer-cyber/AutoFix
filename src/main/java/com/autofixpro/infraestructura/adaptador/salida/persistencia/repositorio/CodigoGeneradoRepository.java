package com.autofixpro.infraestructura.adaptador.salida.persistencia.repositorio;

import com.autofixpro.infraestructura.adaptador.salida.persistencia.entidad.CodigoGeneradoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CodigoGeneradoRepository extends JpaRepository<CodigoGeneradoEntity, Long> {}
