package com.futbolscout.dominio.puerto.entrada;

import com.futbolscout.dominio.modelo.EntradaTablaPosicion;
import java.util.List;

public interface TablaPosicionUseCase {
    List<EntradaTablaPosicion> obtenerTablaPorTorneo(Long torneoId);
    List<EntradaTablaPosicion> recalcularTabla(Long torneoId);
}
