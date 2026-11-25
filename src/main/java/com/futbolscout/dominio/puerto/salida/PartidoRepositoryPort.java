package com.futbolscout.dominio.puerto.salida;

import com.futbolscout.dominio.modelo.Partido;
import java.util.List;
import java.util.Optional;

public interface PartidoRepositoryPort {
    Partido guardar(Partido partido);
    List<Partido> guardarTodos(List<Partido> partidos);
    Optional<Partido> buscarPorId(Long id);
    List<Partido> listarPorTorneoId(Long torneoId);
    List<Partido> listarPorTorneoIdYJornada(Long torneoId, int jornada);
}
