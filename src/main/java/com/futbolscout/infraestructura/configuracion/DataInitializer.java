package com.futbolscout.infraestructura.configuracion;

import com.futbolscout.dominio.modelo.*;
import com.futbolscout.dominio.puerto.entrada.*;
import com.futbolscout.dominio.puerto.salida.EquipoRepositoryPort;
import com.futbolscout.dominio.puerto.salida.JugadorRepositoryPort;
import com.futbolscout.dominio.puerto.salida.OrdenTrabajoRepositoryPort;
import com.futbolscout.dominio.puerto.salida.UsuarioRepositoryPort;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Precarga datos esenciales en la base de datos al iniciar la aplicacion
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

    // Casos de uso AutoFix Pro
    private final ClienteUseCase clienteUseCase;
    private final VehiculoUseCase vehiculoUseCase;
    private final MecanicoUseCase mecanicoUseCase;
    private final RepuestoUseCase repuestoUseCase;
    private final OrdenTrabajoUseCase ordenTrabajoUseCase;
    private final OrdenTrabajoRepositoryPort ordenTrabajoRepository;

    public DataInitializer(UsuarioRepositoryPort usuarioRepository,
                           AutenticacionUseCase autenticacionUseCase,
                           EquipoRepositoryPort equipoRepository,
                           JugadorRepositoryPort jugadorRepository,
                           TorneoUseCase torneoUseCase,
                           PartidoUseCase partidoUseCase,
                           ClienteUseCase clienteUseCase,
                           VehiculoUseCase vehiculoUseCase,
                           MecanicoUseCase mecanicoUseCase,
                           RepuestoUseCase repuestoUseCase,
                           OrdenTrabajoUseCase ordenTrabajoUseCase,
                           OrdenTrabajoRepositoryPort ordenTrabajoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.autenticacionUseCase = autenticacionUseCase;
        this.equipoRepository = equipoRepository;
        this.jugadorRepository = jugadorRepository;
        this.torneoUseCase = torneoUseCase;
        this.partidoUseCase = partidoUseCase;
        this.clienteUseCase = clienteUseCase;
        this.vehiculoUseCase = vehiculoUseCase;
        this.mecanicoUseCase = mecanicoUseCase;
        this.repuestoUseCase = repuestoUseCase;
        this.ordenTrabajoUseCase = ordenTrabajoUseCase;
        this.ordenTrabajoRepository = ordenTrabajoRepository;
    }

    @Override
    public void run(String... args) {
        inicializarAutoFixPro();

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

    private void inicializarAutoFixPro() {
        // 0. Usuarios de AutoFix Pro para inicio de sesión con JWT
        if (!usuarioRepository.existePorUsername("admin")) {
            autenticacionUseCase.registrarUsuario(
                    "admin", "admin123", "Ing. Carlos Quispe (Jefe de Taller)", "admin@autofix.pe", Rol.ADMIN);
            autenticacionUseCase.registrarUsuario(
                    "mecanico", "mecanico123", "Marco Valdivia (Técnico Diésel)", "mecanico@autofix.pe", Rol.MECANICO);
            autenticacionUseCase.registrarUsuario(
                    "cajero", "cajero123", "Edgar Mamani (Recepción & Caja)", "cajero@autofix.pe", Rol.CAJERO);
        }

        if (!clienteUseCase.listarTodos().isEmpty()) {
            asegurarSegundaReparacionHistorica();
            return;
        }

        System.out.println(">>> [AutoFix Pro] Precargando datos iniciales del taller automotriz...");

        // 1. Clientes
        Cliente cli1 = clienteUseCase.registrarCliente(
                "72458912", "Juan Carlos", "Perez Gomez", "954123890", "juan.perez@gmail.com", "Urb. Yanahuara 104, Arequipa");
        Cliente cli2 = clienteUseCase.registrarCliente(
                "20601234567", "Transportes & Logística Sur S.A.C.", "", "980456123", "contacto@transur.pe", "Parque Industrial Mz. D Lote 4, Arequipa");
        Cliente cli3 = clienteUseCase.registrarCliente(
                "41896523", "Maria Elena", "Ramos Benavente", "974512369", "maria.ramos@outlook.com", "Av. Cayma 520, Arequipa");

        // 2. Vehículos
        Vehiculo hilux = vehiculoUseCase.registrarVehiculo(
                "V7A-456", "Toyota", "Hilux 4x4", 2021, "Blanco Perlado", 68500, "8AJBA3CD8E1234567", cli1.getId());
        Vehiculo camion = vehiculoUseCase.registrarVehiculo(
                "V2B-789", "Hyundai", "HD78 Camión Ligero", 2019, "Blanco", 142000, "KMHFA17BPKC765432", cli2.getId());
        Vehiculo sportage = vehiculoUseCase.registrarVehiculo(
                "A3F-912", "Kia", "Sportage", 2023, "Rojo Rubí", 22000, "KNADN811M6K987654", cli3.getId());

        // 3. Mecánicos Técnicos con Especialidades
        Mecanico mec1 = mecanicoUseCase.registrarMecanico(
                null, "Carlos Alberto", "Quispe", EspecialidadMecanico.MOTOR_GASOLINA, "951753852", "carlos.quispe@autofix.pe");
        Mecanico mec2 = mecanicoUseCase.registrarMecanico(
                null, "Marco Antonio", "Valdivia", EspecialidadMecanico.MOTOR_DIESEL, "952852963", "marco.valdivia@autofix.pe");
        Mecanico mec3 = mecanicoUseCase.registrarMecanico(
                null, "Jorge Luis", "Zeballos", EspecialidadMecanico.FRENOS_SUSPENSION, "953951753", "jorge.zeballos@autofix.pe");
        Mecanico mec4 = mecanicoUseCase.registrarMecanico(
                null, "Edgar", "Mamani", EspecialidadMecanico.SISTEMA_ELECTRICO, "954321789", "edgar.mamani@autofix.pe");

        // 4. Catálogo de Repuestos y Almacén
        Repuesto rep1 = repuestoUseCase.registrarRepuesto(
                "FO-TOY-01", "Filtro de Aceite Hilux 1GD", CategoriaRepuesto.FILTROS, "Toyota Genuine Parts",
                15, 4, new BigDecimal("45.00"), new BigDecimal("25.00"), "Estante A-01");

        Repuesto rep2 = repuestoUseCase.registrarRepuesto(
                "LUB-MOB-5W30", "Aceite Sintético Mobil 1 ESP 5W-30 (Galón)", CategoriaRepuesto.LUBRICANTES_FLUIDOS, "Mobil",
                24, 6, new BigDecimal("175.00"), new BigDecimal("120.00"), "Zona Líquidos L-02");

        Repuesto rep3 = repuestoUseCase.registrarRepuesto(
                "PF-HYU-F40", "Juego Pastillas de Freno Delanteras Cerámicas", CategoriaRepuesto.FRENOS, "Brembo",
                8, 2, new BigDecimal("160.00"), new BigDecimal("95.00"), "Estante B-04");

        Repuesto rep4 = repuestoUseCase.registrarRepuesto(
                "FA-KIA-SP23", "Filtro de Aire Motor Sportage", CategoriaRepuesto.FILTROS, "K&N",
                6, 3, new BigDecimal("75.00"), new BigDecimal("42.00"), "Estante A-03");

        Repuesto rep5 = repuestoUseCase.registrarRepuesto(
                "BAT-BOS-S5", "Batería Libre Mantenimiento S5 12V 70Ah", CategoriaRepuesto.ELECTRICO_ILUMINACION, "Bosch",
                2, 3, new BigDecimal("420.00"), new BigDecimal("310.00"), "Baterías E-01"); // En bajo stock

        // 5.1. Orden de Trabajo Histórica Concluida (Hoja de vida clínica previa para V7A-456)
        OrdenTrabajo otHist = ordenTrabajoUseCase.abrirOrden(
                hilux.getId(),
                "Vibración severa en el pedal y chillido metálico al frenar a más de 60 km/h",
                LocalDateTime.now().minusDays(27),
                "Mantenimiento de frenos delanteros y rectificado de discos"
        );
        ordenTrabajoUseCase.asignarMecanico(otHist.getId(), mec1.getId(), "Desgaste crítico en pastillas y alabeo térmico en discos de freno delanteros.");
        ordenTrabajoUseCase.agregarServicio(otHist.getId(), "Rectificado de discos de freno y purgado de líquido DOT4", new BigDecimal("110.00"));
        ordenTrabajoUseCase.agregarRepuesto(otHist.getId(), rep3.getId(), 1); // Pastillas Brembo
        ordenTrabajoUseCase.liquidarYFinalizar(otHist.getId(), "Discos de freno rectificados a tolerancia de fabricante, pastillas Brembo instaladas y circuito purgado con éxito.");
        ordenTrabajoUseCase.entregarVehiculo(otHist.getId());

        // Ajustar fechas pasadas exactas para que el cálculo de demora en el portal muestre 26 horas (1 día y 2 hrs)
        OrdenTrabajo otHistCargada = ordenTrabajoUseCase.obtenerPorId(otHist.getId());
        otHistCargada.setFechaIngreso(LocalDateTime.now().minusDays(28).minusHours(2));
        otHistCargada.setFechaSalida(LocalDateTime.now().minusDays(27));
        ordenTrabajoRepository.guardar(otHistCargada);

        // 5.2. Segunda Orden de Trabajo Histórica Concluida (Hoja de vida previa: Sistema eléctrico y batería)
        OrdenTrabajo otHist2 = ordenTrabajoUseCase.abrirOrden(
                hilux.getId(),
                "Dificultad de arranque en frío por las mañanas, testigo de batería intermitente y caída de tensión",
                LocalDateTime.now().minusDays(59),
                "Mantenimiento eléctrico preventivo del sistema de arranque y carga"
        );
        ordenTrabajoUseCase.asignarMecanico(otHist2.getId(), mec4.getId(), "Batería original con degradación severa de celdas y sulfatación en terminales.");
        ordenTrabajoUseCase.agregarServicio(otHist2.getId(), "Diagnóstico computarizado de sistema de carga y alternador", new BigDecimal("80.00"));
        ordenTrabajoUseCase.agregarServicio(otHist2.getId(), "Instalación de batería nueva, limpieza y protección anticorrosiva de bornes", new BigDecimal("40.00"));
        ordenTrabajoUseCase.agregarRepuesto(otHist2.getId(), rep5.getId(), 1); // Batería Bosch S5
        ordenTrabajoUseCase.liquidarYFinalizar(otHist2.getId(), "Sustitución de acumulador por batería Bosch S5 12V 70Ah, bornes desulfatados y protegidos. Alternador cargando a 14.2V estable.");
        ordenTrabajoUseCase.entregarVehiculo(otHist2.getId());

        // Ajustar fechas pasadas exactas para que el cálculo de demora en el portal muestre 28 horas (1 día y 4 hrs)
        OrdenTrabajo otHist2Cargada = ordenTrabajoUseCase.obtenerPorId(otHist2.getId());
        otHist2Cargada.setFechaIngreso(LocalDateTime.now().minusDays(60).minusHours(4));
        otHist2Cargada.setFechaSalida(LocalDateTime.now().minusDays(59));
        ordenTrabajoRepository.guardar(otHist2Cargada);

        // 5.3. Orden de Trabajo Activa en Proceso para demostración
        OrdenTrabajo otDemo = ordenTrabajoUseCase.abrirOrden(
                hilux.getId(),
                "Mantenimiento preventivo 70,000 km, afinamiento electrónico y revisión general",
                LocalDateTime.now().plusDays(1),
                "Cliente solicita entrega antes de las 18:00 hrs"
        );

        // Asignar mecánico
        ordenTrabajoUseCase.asignarMecanico(otDemo.getId(), mec1.getId(), "Se confirma necesidad de afinamiento, cambio de aceite 5W-30 sintético y purgado.");

        // Agregar servicios de mano de obra
        ordenTrabajoUseCase.agregarServicio(otDemo.getId(), "Servicio de afinamiento y cambio de fluidos", new BigDecimal("120.00"));
        ordenTrabajoUseCase.agregarServicio(otDemo.getId(), "Calibración y limpieza de frenos delanteros y posteriores", new BigDecimal("80.00"));

        // Agregar repuestos (descuenta stock automáticamente en almacén)
        ordenTrabajoUseCase.agregarRepuesto(otDemo.getId(), rep1.getId(), 1);
        ordenTrabajoUseCase.agregarRepuesto(otDemo.getId(), rep2.getId(), 1);

        // Ajustar fecha de ingreso a 5 horas atrás para ver el tiempo transcurrido en vivo
        OrdenTrabajo otDemoCargada = ordenTrabajoUseCase.obtenerPorId(otDemo.getId());
        otDemoCargada.setFechaIngreso(LocalDateTime.now().minusHours(5));
        ordenTrabajoRepository.guardar(otDemoCargada);

        System.out.println(">>> [AutoFix Pro] Datos precargados exitosamente:");
        System.out.println(">>> - 3 Clientes, 3 Vehículos, 4 Mecánicos especializados, 5 Repuestos en catálogo.");
        System.out.println(">>> - 2 Órdenes Históricas Entregadas para " + hilux.getPlaca() + " (OTs: " + otHist.getCodigoOT() + ", " + otHist2.getCodigoOT() + ").");
        System.out.println(">>> - 1 Orden Activa en Taller (Código: " + otDemo.getCodigoOT() + ") en estado EN_REPARACION.");
    }

    /**
     * Asegura que el vehículo con placa V7A-456 cuente con al menos dos reparaciones
     * históricas completadas en su hoja de vida clínica vehicular.
     */
    private void asegurarSegundaReparacionHistorica() {
        try {
            Vehiculo hilux = vehiculoUseCase.buscarPorPlaca("V7A-456");
            if (hilux == null) return;

            List<OrdenTrabajo> ots = ordenTrabajoUseCase.consultarHistorialPorPlaca("V7A-456");
            long entregadas = ots.stream().filter(o -> o.getEstado() == EstadoOrdenTrabajo.ENTREGADO).count();
            if (entregadas >= 2) {
                return;
            }

            Mecanico mecElectrico = mecanicoUseCase.listarTodos().stream()
                    .filter(m -> m.getEspecialidad() == EspecialidadMecanico.SISTEMA_ELECTRICO)
                    .findFirst()
                    .orElse(!mecanicoUseCase.listarTodos().isEmpty() ? mecanicoUseCase.listarTodos().get(0) : null);

            Repuesto repBateria = repuestoUseCase.listarCatalogo().stream()
                    .filter(r -> "BAT-BOS-S5".equals(r.getCodigoOEM()))
                    .findFirst()
                    .orElse(null);

            String nombreMec = mecElectrico != null ?
                    mecElectrico.getNombreCompleto() + " (" + mecElectrico.getEspecialidad() + ")" :
                    "Edgar Mamani (SISTEMA_ELECTRICO)";
            Long idMec = mecElectrico != null ? mecElectrico.getId() : 4L;

            OrdenTrabajo otHist2 = new OrdenTrabajo(
                    null,
                    "OT-2609-1000",
                    hilux.getId(),
                    hilux.getPlaca(),
                    hilux.getClienteId(),
                    "Juan Carlos Perez Gomez",
                    idMec,
                    nombreMec,
                    LocalDateTime.now().minusDays(60).minusHours(4),
                    LocalDateTime.now().minusDays(59),
                    EstadoOrdenTrabajo.ENTREGADO,
                    "Dificultad de arranque en frío por las mañanas, testigo de batería intermitente y caída de tensión",
                    "Sustitución de acumulador por batería Bosch S5 12V 70Ah, bornes desulfatados y protegidos. Alternador cargando a 14.2V estable.",
                    "Mantenimiento eléctrico preventivo del sistema de arranque y carga"
            );
            otHist2.setFechaSalida(LocalDateTime.now().minusDays(59));

            otHist2.agregarServicio(new DetalleServicioOT(null, null, "Diagnóstico computarizado de sistema de carga y alternador", new BigDecimal("80.00")));
            otHist2.agregarServicio(new DetalleServicioOT(null, null, "Instalación de batería nueva, limpieza y protección anticorrosiva de bornes", new BigDecimal("40.00")));

            if (repBateria != null) {
                otHist2.agregarRepuesto(new DetalleRepuestoOT(null, null, repBateria.getId(), repBateria.getNombre(), 1, repBateria.getPrecioVenta()));
            }

            ordenTrabajoRepository.guardar(otHist2);
            System.out.println(">>> [AutoFix Pro] Segunda reparación histórica asegurada para placa V7A-456 (OT: OT-2609-1000).");
        } catch (Exception e) {
            System.err.println(">>> [AutoFix Pro] Error asegurando segunda reparación histórica: " + e.getMessage());
        }
    }
}
