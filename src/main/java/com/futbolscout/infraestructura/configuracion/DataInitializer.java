package com.futbolscout.infraestructura.configuracion;

import com.futbolscout.dominio.modelo.*;
import com.futbolscout.dominio.puerto.entrada.AutenticacionUseCase;
import com.futbolscout.dominio.puerto.entrada.PartidoUseCase;
import com.futbolscout.dominio.puerto.entrada.TorneoUseCase;
import com.futbolscout.dominio.puerto.salida.EquipoRepositoryPort;
import com.futbolscout.dominio.puerto.salida.JugadorRepositoryPort;
import com.futbolscout.dominio.puerto.salida.UsuarioRepositoryPort;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Precarga datos esenciales en PostgreSQL al iniciar la aplicacion
 * para que la demo de la exposicion funcione de forma inmediata.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepositoryPort usuarioRepository;
    private final AutenticacionUseCase autenticacionUseCase;
    private final EquipoRepositoryPort equipoRepository;
    private final JugadorRepositoryPort jugadorRepository;
    private final TorneoUseCase torneoUseCase;
    private final PartidoUseCase partidoUseCase;

    public DataInitializer(UsuarioRepositoryPort usuarioRepository,
                           AutenticacionUseCase autenticacionUseCase,
                           EquipoRepositoryPort equipoRepository,
                           JugadorRepositoryPort jugadorRepository,
                           TorneoUseCase torneoUseCase,
                           PartidoUseCase partidoUseCase) {
        this.usuarioRepository = usuarioRepository;
        this.autenticacionUseCase = autenticacionUseCase;
        this.equipoRepository = equipoRepository;
        this.jugadorRepository = jugadorRepository;
        this.torneoUseCase = torneoUseCase;
        this.partidoUseCase = partidoUseCase;
    }

    @Override
    public void run(String... args) {
        // Solo inicializar si no existen usuarios
        if (usuarioRepository.existePorUsername("organizador")) {
            return;
        }

        System.out.println(">>> [FutbolScout] Inicializando datos semilla en PostgreSQL...");

        // 1. Usuarios con roles (contraseñas listas para la sustentación)
        Usuario organizador = autenticacionUseCase.registrarUsuario(
                "organizador", "admin123", "Carlos Organizador", "organizador@futbolscout.com", Rol.ORGANIZADOR);
        Usuario arbitro = autenticacionUseCase.registrarUsuario(
                "arbitro", "arbitro123", "Víctor Carrillo", "arbitro@futbolscout.com", Rol.ARBITRO);
        Usuario visor = autenticacionUseCase.registrarUsuario(
                "scout", "scout123", "Paolo Scout", "scout@futbolscout.com", Rol.VISOR);

        // 2. Equipos con sus escudos oficiales
        Equipo melgar = equipoRepository.guardar(new Equipo(null, "FBC Melgar", "Arequipa", "Sub-20", "/img/escudos/fbc-melgar.svg"));
        Equipo cristal = equipoRepository.guardar(new Equipo(null, "Sporting Cristal", "Lima", "Sub-20", "/img/escudos/sporting-cristal.svg"));
        Equipo alianza = equipoRepository.guardar(new Equipo(null, "Alianza Lima", "Lima", "Sub-20", "/img/escudos/alianza-lima.svg"));
        Equipo universitario = equipoRepository.guardar(new Equipo(null, "Universitario", "Lima", "Sub-20", "/img/escudos/universitario.svg"));

        // 3. Jugadores con estadísticas (para lucir los filtros del visor)
        // Melgar
        Jugador j1 = jugadorRepository.guardar(new Jugador(null, melgar.getId(), "Kenji", "Cabrera", 19, 11, PosicionJugador.DELANTERO, PieHabil.IZQUIERDO, 1.76, 6, 4, 8));
        Jugador j2 = jugadorRepository.guardar(new Jugador(null, melgar.getId(), "Alec", "Deneumostier", 20, 4, PosicionJugador.DEFENSOR, PieHabil.DERECHO, 1.83, 1, 0, 8));
        Jugador j3 = jugadorRepository.guardar(new Jugador(null, melgar.getId(), "Carlos", "Cáceda Jr.", 18, 1, PosicionJugador.ARQUERO, PieHabil.DERECHO, 1.88, 0, 0, 8));
        Jugador j4 = jugadorRepository.guardar(new Jugador(null, melgar.getId(), "Walter", "Tandazo", 20, 8, PosicionJugador.MEDIOCAMPISTA, PieHabil.DERECHO, 1.73, 2, 3, 8));

        // Cristal
        Jugador j5 = jugadorRepository.guardar(new Jugador(null, cristal.getId(), "Joao", "Grimaldo", 20, 7, PosicionJugador.DELANTERO, PieHabil.DERECHO, 1.77, 8, 5, 8));
        Jugador j6 = jugadorRepository.guardar(new Jugador(null, cristal.getId(), "Jostin", "Alarcón", 21, 10, PosicionJugador.MEDIOCAMPISTA, PieHabil.AMBIDIESTRO, 1.75, 4, 6, 8));
        Jugador j7 = jugadorRepository.guardar(new Jugador(null, cristal.getId(), "Ignácio", "Da Silva Jr.", 20, 5, PosicionJugador.DEFENSOR, PieHabil.DERECHO, 1.85, 2, 1, 8));
        Jugador j8 = jugadorRepository.guardar(new Jugador(null, cristal.getId(), "Diego", "Enríquez", 21, 12, PosicionJugador.ARQUERO, PieHabil.DERECHO, 1.86, 0, 0, 8));

        // Alianza
        Jugador j9 = jugadorRepository.guardar(new Jugador(null, alianza.getId(), "Víctor", "Guzmán", 18, 9, PosicionJugador.DELANTERO, PieHabil.DERECHO, 1.89, 5, 2, 8));
        Jugador j10 = jugadorRepository.guardar(new Jugador(null, alianza.getId(), "Bassco", "Soyer", 17, 10, PosicionJugador.MEDIOCAMPISTA, PieHabil.IZQUIERDO, 1.74, 3, 4, 8));

        // Universitario
        Jugador j11 = jugadorRepository.guardar(new Jugador(null, universitario.getId(), "Piero", "Guzmán", 20, 19, PosicionJugador.DEFENSOR, PieHabil.DERECHO, 1.87, 1, 0, 8));
        Jugador j12 = jugadorRepository.guardar(new Jugador(null, universitario.getId(), "Chase", "Villanueva", 19, 14, PosicionJugador.DELANTERO, PieHabil.IZQUIERDO, 1.78, 4, 3, 8));

        // 4. Crear Torneo y registrar equipos
        Torneo torneo = torneoUseCase.crearTorneo("Copa Elite Juvenil 2026", "Sub-20", LocalDate.now(), LocalDate.now().plusMonths(3));
        torneoUseCase.registrarEquipoEnTorneo(torneo.getId(), melgar.getId());
        torneoUseCase.registrarEquipoEnTorneo(torneo.getId(), cristal.getId());
        torneoUseCase.registrarEquipoEnTorneo(torneo.getId(), alianza.getId());
        torneoUseCase.registrarEquipoEnTorneo(torneo.getId(), universitario.getId());

        // 5. Generar Fixture Round-Robin automático (6 partidos en 3 jornadas)
        List<Partido> fixture = torneoUseCase.generarFixture(torneo.getId());

        // 6. Poner el primer partido en juego para que la demo del árbitro sea inmediata
        if (!fixture.isEmpty()) {
            Partido partido1 = fixture.get(0);
            partidoUseCase.iniciarPartido(partido1.getId());
        }

        System.out.println(">>> [FutbolScout] Datos precargados exitosamente en PostgreSQL:");
        System.out.println(">>> - Usuarios: organizador/admin123, arbitro/arbitro123, scout/scout123");
        System.out.println(">>> - Torneo 'Copa Elite Juvenil 2026' con 4 clubes y 6 partidos programados.");
        System.out.println(">>> - Partido #" + fixture.get(0).getId() + " en estado EN_JUEGO listo para registrar gol.");
    }
}
