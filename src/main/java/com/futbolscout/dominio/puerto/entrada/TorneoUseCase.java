package com.futbolscout.dominio.puerto.entrada;

import com.futbolscout.dominio.modelo.Partido;
import com.futbolscout.dominio.modelo.Torneo;
import java.time.LocalDate;
import java.util.List;

public interface TorneoUseCase {
    Torneo crearTorneo(String nombre, String categoria, LocalDate fechaInicio, LocalDate fechaFin);
    Torneo registrarEquipoEnTorneo(Long torneoId, Long equipoId);
    List<Partido> generarFixture(Long torneoId);
    Torneo obtenerTorneoPorId(Long torneoId);
    List<Torneo> listarTorneos();
}
