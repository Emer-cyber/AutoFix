package com.futbolscout.aplicacion.servicio;

import com.futbolscout.dominio.excepcion.RecursoNoEncontradoExcepcion;
import com.futbolscout.dominio.excepcion.ReglaNegocioExcepcion;
import com.futbolscout.dominio.modelo.EntradaTablaPosicion;
import com.futbolscout.dominio.modelo.Equipo;
import com.futbolscout.dominio.modelo.EstadoPartido;
import com.futbolscout.dominio.modelo.EstadoTorneo;
import com.futbolscout.dominio.modelo.Partido;
import com.futbolscout.dominio.modelo.Torneo;
import com.futbolscout.dominio.puerto.entrada.TorneoUseCase;
import com.futbolscout.dominio.puerto.salida.EquipoRepositoryPort;
import com.futbolscout.dominio.puerto.salida.PartidoRepositoryPort;
import com.futbolscout.dominio.puerto.salida.TablaPosicionRepositoryPort;
import com.futbolscout.dominio.puerto.salida.TorneoRepositoryPort;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TorneoService implements TorneoUseCase {

    private final TorneoRepositoryPort torneoRepository;
    private final EquipoRepositoryPort equipoRepository;
    private final PartidoRepositoryPort partidoRepository;
    private final TablaPosicionRepositoryPort tablaPosicionRepository;

    public TorneoService(TorneoRepositoryPort torneoRepository,
                         EquipoRepositoryPort equipoRepository,
                         PartidoRepositoryPort partidoRepository,
                         TablaPosicionRepositoryPort tablaPosicionRepository) {
        this.torneoRepository = torneoRepository;
        this.equipoRepository = equipoRepository;
        this.partidoRepository = partidoRepository;
        this.tablaPosicionRepository = tablaPosicionRepository;
    }

    @Override
    public Torneo crearTorneo(String nombre, String categoria, LocalDate fechaInicio, LocalDate fechaFin) {
        Torneo nuevoTorneo = new Torneo(null, nombre, categoria, fechaInicio, fechaFin, EstadoTorneo.CONFIGURACION, new ArrayList<>());
        return torneoRepository.guardar(nuevoTorneo);
    }

    @Override
    public Torneo registrarEquipoEnTorneo(Long torneoId, Long equipoId) {
        Torneo torneo = obtenerTorneoPorId(torneoId);
        Equipo equipo = equipoRepository.buscarPorId(equipoId)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Equipo no encontrado con ID: " + equipoId));

        torneo.agregarEquipo(equipo.getId());
        Torneo torneoActualizado = torneoRepository.guardar(torneo);

        // Inicializar entrada en la tabla de posiciones si no existe
        if (tablaPosicionRepository.buscarPorTorneoIdYEquipoId(torneoId, equipoId).isEmpty()) {
            EntradaTablaPosicion entradaInicial = EntradaTablaPosicion.inicial(torneoId, equipoId, equipo.getNombre());
            tablaPosicionRepository.guardar(entradaInicial);
        }

        return torneoActualizado;
    }

    @Override
    public List<Partido> generarFixture(Long torneoId) {
        Torneo torneo = obtenerTorneoPorId(torneoId);
        List<Long> equipos = new ArrayList<>(torneo.getEquiposIds());

        if (equipos.size() < 2) {
            throw new ReglaNegocioExcepcion("Se requieren al menos 2 equipos para generar el fixture del torneo");
        }

        // Si ya existen partidos para este torneo, no permitir regenerar
        List<Partido> partidosExistentes = partidoRepository.listarPorTorneoId(torneoId);
        if (!partidosExistentes.isEmpty()) {
            throw new ReglaNegocioExcepcion("El fixture ya fue generado previamente para este torneo");
        }

        torneo.iniciarTorneo();
        torneoRepository.guardar(torneo);

        // Algoritmo Round-Robin (Todos contra todos)
        boolean equipoFicticioAgregado = false;
        if (equipos.size() % 2 != 0) {
            equipos.add(-1L); // -1 representa descanso (BYE)
            equipoFicticioAgregado = true;
        }

        int totalEquipos = equipos.size();
        int totalJornadas = totalEquipos - 1;
        int partidosPorJornada = totalEquipos / 2;

        List<Partido> fixtureGenerado = new ArrayList<>();
        LocalDate fechaBase = torneo.getFechaInicio() != null ? torneo.getFechaInicio() : LocalDate.now();

        for (int jornada = 1; jornada <= totalJornadas; jornada++) {
            LocalDateTime fechaHoraJornada = fechaBase.plusWeeks(jornada - 1).atTime(15, 0);

            for (int i = 0; i < partidosPorJornada; i++) {
                Long local = equipos.get(i);
                Long visitante = equipos.get(totalEquipos - 1 - i);

                // Omitir si alguno es el equipo ficticio de descanso
                if (local.equals(-1L) || visitante.equals(-1L)) {
                    continue;
                }

                // Alternar localía en jornadas pares para balancear
                if (jornada % 2 == 0) {
                    Long temp = local;
                    local = visitante;
                    visitante = temp;
                }

                Partido partido = new Partido(
                        null,
                        torneoId,
                        jornada,
                        local,
                        visitante,
                        0,
                        0,
                        EstadoPartido.PROGRAMADO,
                        fechaHoraJornada.plusHours(i * 2L)
                );
                fixtureGenerado.add(partido);
            }

            // Rotar los equipos manteniendo el primer equipo fijo
            Long fijo = equipos.get(0);
            List<Long> resto = new ArrayList<>(equipos.subList(1, totalEquipos));
            Collections.rotate(resto, 1);
            equipos.clear();
            equipos.add(fijo);
            equipos.addAll(resto);
        }

        return partidoRepository.guardarTodos(fixtureGenerado);
    }

    @Override
    public Torneo obtenerTorneoPorId(Long torneoId) {
        return torneoRepository.buscarPorId(torneoId)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Torneo no encontrado con ID: " + torneoId));
    }

    @Override
    public List<Torneo> listarTorneos() {
        return torneoRepository.listarTodos();
    }
}
