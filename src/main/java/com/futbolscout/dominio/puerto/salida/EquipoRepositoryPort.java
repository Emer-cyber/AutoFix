package com.futbolscout.dominio.puerto.salida;

import com.futbolscout.dominio.modelo.Equipo;
import java.util.List;
import java.util.Optional;

public interface EquipoRepositoryPort {
    Equipo guardar(Equipo equipo);
    Optional<Equipo> buscarPorId(Long id);
    List<Equipo> listarTodos();
    List<Equipo> listarPorIds(List<Long> ids);
}
