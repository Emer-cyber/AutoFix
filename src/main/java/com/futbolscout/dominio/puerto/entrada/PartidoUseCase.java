package com.futbolscout.dominio.puerto.entrada;

import com.futbolscout.dominio.modelo.EventoPartido;
import com.futbolscout.dominio.modelo.Partido;
import java.util.List;

public interface PartidoUseCase {
    Partido iniciarPartido(Long partidoId);
    Partido registrarGol(Long partidoId, Long jugadorId, Long equipoId, int minuto);
    Partido corregirMarcador(Long partidoId, int golesLocal, int golesVisitante);
    Partido finalizarPartido(Long partidoId);
    Partido obtenerPartidoPorId(Long partidoId);
    List<Partido> listarPartidosPorTorneo(Long torneoId);
    List<EventoPartido> listarEventosPorPartido(Long partidoId);
}
