package com.futbolscout.dominio.puerto.salida;

import com.futbolscout.dominio.modelo.EventoPartido;
import java.util.List;

public interface EventoPartidoRepositoryPort {
    EventoPartido guardar(EventoPartido evento);
    List<EventoPartido> listarPorPartidoId(Long partidoId);
}
