package com.futbolscout.dominio.puerto.entrada;

import com.futbolscout.dominio.modelo.EntradaListaSeguimiento;
import com.futbolscout.dominio.modelo.Jugador;
import com.futbolscout.dominio.modelo.PosicionJugador;
import java.util.List;

public interface VisoriaUseCase {
    List<Jugador> buscarTalentos(PosicionJugador posicion, Integer edadMinima, Integer edadMaxima, Integer golesMinimos);
    EntradaListaSeguimiento agregarJugadorASeguimiento(Long visorId, Long jugadorId, int calificacion, String notas);
    List<EntradaListaSeguimiento> obtenerListaSeguimiento(Long visorId);
    void removerDeSeguimiento(Long visorId, Long jugadorId);
}
