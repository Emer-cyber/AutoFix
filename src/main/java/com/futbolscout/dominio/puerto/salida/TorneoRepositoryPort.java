package com.futbolscout.dominio.puerto.salida;

import com.futbolscout.dominio.modelo.Torneo;
import java.util.List;
import java.util.Optional;

public interface TorneoRepositoryPort {
    Torneo guardar(Torneo torneo);
    Optional<Torneo> buscarPorId(Long id);
    List<Torneo> listarTodos();
    void eliminar(Long id);
}
