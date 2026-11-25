package com.futbolscout.aplicacion.servicio;

import com.futbolscout.dominio.excepcion.RecursoNoEncontradoExcepcion;
import com.futbolscout.dominio.excepcion.ReglaNegocioExcepcion;
import com.futbolscout.dominio.modelo.EventoPartido;
import com.futbolscout.dominio.modelo.Jugador;
import com.futbolscout.dominio.modelo.Partido;
import com.futbolscout.dominio.modelo.TipoEventoPartido;
import com.futbolscout.dominio.puerto.entrada.PartidoUseCase;
import com.futbolscout.dominio.puerto.entrada.TablaPosicionUseCase;
import com.futbolscout.dominio.puerto.salida.EventoPartidoRepositoryPort;
import com.futbolscout.dominio.puerto.salida.JugadorRepositoryPort;
import com.futbolscout.dominio.puerto.salida.PartidoRepositoryPort;

import java.util.List;

public class PartidoService implements PartidoUseCase {

    private final PartidoRepositoryPort partidoRepository;
    private final EventoPartidoRepositoryPort eventoPartidoRepository;
    private final JugadorRepositoryPort jugadorRepository;
    private final TablaPosicionUseCase tablaPosicionUseCase;

    public PartidoService(PartidoRepositoryPort partidoRepository,
                          EventoPartidoRepositoryPort eventoPartidoRepository,
                          JugadorRepositoryPort jugadorRepository,
                          TablaPosicionUseCase tablaPosicionUseCase) {
        this.partidoRepository = partidoRepository;
        this.eventoPartidoRepository = eventoPartidoRepository;
        this.jugadorRepository = jugadorRepository;
        this.tablaPosicionUseCase = tablaPosicionUseCase;
    }

    @Override
    public Partido iniciarPartido(Long partidoId) {
        Partido partido = obtenerPartidoPorId(partidoId);
        partido.iniciar();
        Partido guardado = partidoRepository.guardar(partido);
        tablaPosicionUseCase.recalcularTabla(partido.getTorneoId());
        return guardado;
    }

    @Override
    public Partido registrarGol(Long partidoId, Long jugadorId, Long equipoId, int minuto) {
        Partido partido = obtenerPartidoPorId(partidoId);

        if (equipoId.equals(partido.getEquipoLocalId())) {
            partido.registrarGolLocal();
        } else if (equipoId.equals(partido.getEquipoVisitanteId())) {
            partido.registrarGolVisitante();
        } else {
            throw new ReglaNegocioExcepcion("El equipo indicado no participa en este partido");
        }

        // Si se especificó jugador, actualizar sus estadísticas individuales
        if (jugadorId != null) {
            Jugador jugador = jugadorRepository.buscarPorId(jugadorId)
                    .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Jugador no encontrado con ID: " + jugadorId));
            jugador.registrarGol();
            jugadorRepository.guardar(jugador);
        }

        // Registrar evento de gol en el acta del partido
        EventoPartido evento = new EventoPartido(
                null,
                partidoId,
                minuto,
                TipoEventoPartido.GOL,
                jugadorId,
                equipoId,
                "Gol anotado en el minuto " + minuto
        );
        eventoPartidoRepository.guardar(evento);

        // Guardar marcador actualizado y recalcular atómicamente la tabla de posiciones
        Partido partidoActualizado = partidoRepository.guardar(partido);
        tablaPosicionUseCase.recalcularTabla(partido.getTorneoId());

        return partidoActualizado;
    }

    @Override
    public Partido corregirMarcador(Long partidoId, int golesLocal, int golesVisitante) {
        Partido partido = obtenerPartidoPorId(partidoId);
        partido.corregirMarcador(golesLocal, golesVisitante);

        Partido partidoActualizado = partidoRepository.guardar(partido);
        tablaPosicionUseCase.recalcularTabla(partido.getTorneoId());

        return partidoActualizado;
    }

    @Override
    public Partido finalizarPartido(Long partidoId) {
        Partido partido = obtenerPartidoPorId(partidoId);
        partido.finalizar();

        Partido partidoActualizado = partidoRepository.guardar(partido);
        tablaPosicionUseCase.recalcularTabla(partido.getTorneoId());

        return partidoActualizado;
    }

    @Override
    public Partido obtenerPartidoPorId(Long partidoId) {
        return partidoRepository.buscarPorId(partidoId)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Partido no encontrado con ID: " + partidoId));
    }

    @Override
    public List<Partido> listarPartidosPorTorneo(Long torneoId) {
        return partidoRepository.listarPorTorneoId(torneoId);
    }

    @Override
    public List<EventoPartido> listarEventosPorPartido(Long partidoId) {
        return eventoPartidoRepository.listarPorPartidoId(partidoId);
    }
}
