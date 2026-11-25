package com.futbolscout.dominio.puerto.salida;

import com.futbolscout.dominio.modelo.EntradaTablaPosicion;
import java.util.List;
import java.util.Optional;

public interface TablaPosicionRepositoryPort {
    EntradaTablaPosicion guardar(EntradaTablaPosicion entrada);
    List<EntradaTablaPosicion> guardarTodas(List<EntradaTablaPosicion> entradas);
    List<EntradaTablaPosicion> listarPorTorneoIdOrdenado(Long torneoId);
    Optional<EntradaTablaPosicion> buscarPorTorneoIdYEquipoId(Long torneoId, Long equipoId);
    void eliminarPorTorneoId(Long torneoId);
}
