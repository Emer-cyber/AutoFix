package com.futbolscout.dominio.puerto.salida;

import com.futbolscout.dominio.modelo.EntradaListaSeguimiento;
import java.util.List;
import java.util.Optional;

public interface ListaSeguimientoRepositoryPort {
    EntradaListaSeguimiento guardar(EntradaListaSeguimiento entrada);
    Optional<EntradaListaSeguimiento> buscarPorVisorIdYJugadorId(Long visorId, Long jugadorId);
    List<EntradaListaSeguimiento> listarPorVisorId(Long visorId);
    void eliminar(Long visorId, Long jugadorId);
}
