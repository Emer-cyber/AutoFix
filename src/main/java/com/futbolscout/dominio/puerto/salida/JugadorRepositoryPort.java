package com.futbolscout.dominio.puerto.salida;

import com.futbolscout.dominio.modelo.Jugador;
import com.futbolscout.dominio.modelo.PosicionJugador;
import java.util.List;
import java.util.Optional;

public interface JugadorRepositoryPort {
    Jugador guardar(Jugador jugador);
    Optional<Jugador> buscarPorId(Long id);
    List<Jugador> listarTodos();
    List<Jugador> listarPorEquipoId(Long equipoId);
    List<Jugador> filtrar(PosicionJugador posicion, Integer edadMinima, Integer edadMaxima, Integer golesMinimos);
}
