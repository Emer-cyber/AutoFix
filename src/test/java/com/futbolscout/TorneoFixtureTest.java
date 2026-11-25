package com.futbolscout;

import com.futbolscout.aplicacion.servicio.TorneoService;
import com.futbolscout.dominio.modelo.Equipo;
import com.futbolscout.dominio.modelo.EstadoPartido;
import com.futbolscout.dominio.modelo.EstadoTorneo;
import com.futbolscout.dominio.modelo.Partido;
import com.futbolscout.dominio.modelo.Torneo;
import com.futbolscout.dominio.puerto.salida.EquipoRepositoryPort;
import com.futbolscout.dominio.puerto.salida.PartidoRepositoryPort;
import com.futbolscout.dominio.puerto.salida.TablaPosicionRepositoryPort;
import com.futbolscout.dominio.puerto.salida.TorneoRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TorneoFixtureTest {

    private TorneoRepositoryPort torneoRepository;
    private EquipoRepositoryPort equipoRepository;
    private PartidoRepositoryPort partidoRepository;
    private TablaPosicionRepositoryPort tablaPosicionRepository;
    private TorneoService torneoService;

    // Repositorios en memoria simulados (In-Memory Stubs sin Spring ni DB)
    private final Map<Long, Torneo> torneosMemoria = new HashMap<>();
    private final Map<Long, Equipo> equiposMemoria = new HashMap<>();
    private final List<Partido> partidosMemoria = new ArrayList<>();

    @BeforeEach
    void setUp() {
        torneosMemoria.clear();
        equiposMemoria.clear();
        partidosMemoria.clear();

        torneoRepository = new TorneoRepositoryPort() {
            @Override
            public Torneo guardar(Torneo torneo) {
                Long id = torneo.getId() != null ? torneo.getId() : (long) (torneosMemoria.size() + 1);
                Torneo guardado = new Torneo(id, torneo.getNombre(), torneo.getCategoria(),
                        torneo.getFechaInicio(), torneo.getFechaFin(), torneo.getEstado(), torneo.getEquiposIds());
                torneosMemoria.put(id, guardado);
                return guardado;
            }

            @Override
            public Optional<Torneo> buscarPorId(Long id) {
                return Optional.ofNullable(torneosMemoria.get(id));
            }

            @Override
            public List<Torneo> listarTodos() {
                return new ArrayList<>(torneosMemoria.values());
            }

            @Override
            public void eliminar(Long id) {
                torneosMemoria.remove(id);
            }
        };

        equipoRepository = new EquipoRepositoryPort() {
            @Override
            public Equipo guardar(Equipo equipo) {
                Long id = equipo.getId() != null ? equipo.getId() : (long) (equiposMemoria.size() + 1);
                Equipo guardado = new Equipo(id, equipo.getNombre(), equipo.getCiudad(), equipo.getCategoria());
                equiposMemoria.put(id, guardado);
                return guardado;
            }

            @Override
            public Optional<Equipo> buscarPorId(Long id) {
                return Optional.ofNullable(equiposMemoria.get(id));
            }

            @Override
            public List<Equipo> listarTodos() {
                return new ArrayList<>(equiposMemoria.values());
            }

            @Override
            public List<Equipo> listarPorIds(List<Long> ids) {
                return ids.stream().map(equiposMemoria::get).toList();
            }
        };

        partidoRepository = new PartidoRepositoryPort() {
            @Override
            public Partido guardar(Partido partido) {
                partidosMemoria.add(partido);
                return partido;
            }

            @Override
            public List<Partido> guardarTodos(List<Partido> partidos) {
                partidosMemoria.addAll(partidos);
                return partidos;
            }

            @Override
            public Optional<Partido> buscarPorId(Long id) {
                return partidosMemoria.stream().filter(p -> p.getId().equals(id)).findFirst();
            }

            @Override
            public List<Partido> listarPorTorneoId(Long torneoId) {
                return partidosMemoria.stream().filter(p -> p.getTorneoId().equals(torneoId)).toList();
            }

            @Override
            public List<Partido> listarPorTorneoIdYJornada(Long torneoId, int jornada) {
                return partidosMemoria.stream()
                        .filter(p -> p.getTorneoId().equals(torneoId) && p.getJornada() == jornada)
                        .toList();
            }
        };

        tablaPosicionRepository = new TablaPosicionRepositoryPort() {
            @Override
            public com.futbolscout.dominio.modelo.EntradaTablaPosicion guardar(com.futbolscout.dominio.modelo.EntradaTablaPosicion entrada) {
                return entrada;
            }

            @Override
            public List<com.futbolscout.dominio.modelo.EntradaTablaPosicion> guardarTodas(List<com.futbolscout.dominio.modelo.EntradaTablaPosicion> entradas) {
                return entradas;
            }

            @Override
            public List<com.futbolscout.dominio.modelo.EntradaTablaPosicion> listarPorTorneoIdOrdenado(Long torneoId) {
                return List.of();
            }

            @Override
            public Optional<com.futbolscout.dominio.modelo.EntradaTablaPosicion> buscarPorTorneoIdYEquipoId(Long torneoId, Long equipoId) {
                return Optional.empty();
            }

            @Override
            public void eliminarPorTorneoId(Long torneoId) {}
        };

        torneoService = new TorneoService(torneoRepository, equipoRepository, partidoRepository, tablaPosicionRepository);
    }

    @Test
    @DisplayName("Debe generar fixture Round-Robin de 4 equipos con 3 jornadas y 6 partidos")
    void debeGenerarFixtureCorrectamenteParaCuatroEquipos() {
        // Arrange: Crear torneo y 4 equipos
        Torneo torneo = torneoService.crearTorneo("Copa Arequipa Sub-17", "Sub-17", LocalDate.now(), LocalDate.now().plusMonths(2));
        Equipo e1 = equipoRepository.guardar(new Equipo(1L, "FBC Melgar", "Arequipa", "Sub-17"));
        Equipo e2 = equipoRepository.guardar(new Equipo(2L, "Cienciano", "Cusco", "Sub-17"));
        Equipo e3 = equipoRepository.guardar(new Equipo(3L, "Aurora", "Arequipa", "Sub-17"));
        Equipo e4 = equipoRepository.guardar(new Equipo(4L, "Sporting Cristal", "Lima", "Sub-17"));

        torneoService.registrarEquipoEnTorneo(torneo.getId(), e1.getId());
        torneoService.registrarEquipoEnTorneo(torneo.getId(), e2.getId());
        torneoService.registrarEquipoEnTorneo(torneo.getId(), e3.getId());
        torneoService.registrarEquipoEnTorneo(torneo.getId(), e4.getId());

        // Act: Generar Fixture
        List<Partido> fixture = torneoService.generarFixture(torneo.getId());

        // Assert: 4 equipos -> N-1 = 3 jornadas, N*(N-1)/2 = 6 partidos
        assertEquals(6, fixture.size(), "Para 4 equipos deben generarse exactamente 6 partidos");

        long partidosJornada1 = fixture.stream().filter(p -> p.getJornada() == 1).count();
        long partidosJornada2 = fixture.stream().filter(p -> p.getJornada() == 2).count();
        long partidosJornada3 = fixture.stream().filter(p -> p.getJornada() == 3).count();

        assertEquals(2, partidosJornada1);
        assertEquals(2, partidosJornada2);
        assertEquals(2, partidosJornada3);

        Torneo torneoActualizado = torneoService.obtenerTorneoPorId(torneo.getId());
        assertEquals(EstadoTorneo.EN_CURSO, torneoActualizado.getEstado());
        fixture.forEach(p -> assertEquals(EstadoPartido.PROGRAMADO, p.getEstado()));
    }
}
