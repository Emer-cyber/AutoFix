package com.autofixpro;

import com.autofixpro.aplicacion.servicio.*;
import com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion;
import com.autofixpro.dominio.modelo.*;
import com.autofixpro.dominio.puerto.salida.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias de Lógica de Negocio - AutoFix Pro")
class AutoFixProFlujoTest {

    private ClienteRepositoryPort clienteRepo;
    private VehiculoRepositoryPort vehiculoRepo;
    private MecanicoRepositoryPort mecanicoRepo;
    private RepuestoRepositoryPort repuestoRepo;
    private OrdenTrabajoRepositoryPort otRepo;

    private ClienteService clienteService;
    private VehiculoService vehiculoService;
    private MecanicoService mecanicoService;
    private RepuestoService repuestoService;
    private OrdenTrabajoService otService;

    // Repositorios Fakes en memoria
    private final Map<Long, Cliente> clientesMemoria = new HashMap<>();
    private final Map<Long, Vehiculo> vehiculosMemoria = new HashMap<>();
    private final Map<Long, Mecanico> mecanicosMemoria = new HashMap<>();
    private final Map<Long, Repuesto> repuestosMemoria = new HashMap<>();
    private final Map<Long, OrdenTrabajo> otsMemoria = new HashMap<>();

    @BeforeEach
    void setUp() {
        clientesMemoria.clear();
        vehiculosMemoria.clear();
        mecanicosMemoria.clear();
        repuestosMemoria.clear();
        otsMemoria.clear();

        clienteRepo = new ClienteRepositoryPort() {
            @Override
            public Cliente guardar(Cliente c) {
                Long id = c.getId() != null ? c.getId() : (long) (clientesMemoria.size() + 1);
                c.setId(id);
                clientesMemoria.put(id, c);
                return c;
            }
            @Override
            public Optional<Cliente> buscarPorId(Long id) { return Optional.ofNullable(clientesMemoria.get(id)); }
            @Override
            public Optional<Cliente> buscarPorDniRuc(String doc) {
                return clientesMemoria.values().stream().filter(c -> c.getDniRuc().equalsIgnoreCase(doc)).findFirst();
            }
            @Override
            public List<Cliente> listarTodos() { return new ArrayList<>(clientesMemoria.values()); }
            @Override
            public boolean existePorDniRuc(String doc) {
                return clientesMemoria.values().stream().anyMatch(c -> c.getDniRuc().equalsIgnoreCase(doc));
            }
            @Override
            public void eliminar(Long id) { clientesMemoria.remove(id); }
        };

        vehiculoRepo = new VehiculoRepositoryPort() {
            @Override
            public Vehiculo guardar(Vehiculo v) {
                Long id = v.getId() != null ? v.getId() : (long) (vehiculosMemoria.size() + 1);
                v.setId(id);
                vehiculosMemoria.put(id, v);
                return v;
            }
            @Override
            public Optional<Vehiculo> buscarPorId(Long id) { return Optional.ofNullable(vehiculosMemoria.get(id)); }
            @Override
            public Optional<Vehiculo> buscarPorPlaca(String placa) {
                return vehiculosMemoria.values().stream().filter(v -> v.getPlaca().equalsIgnoreCase(placa)).findFirst();
            }
            @Override
            public List<Vehiculo> listarPorCliente(Long cid) {
                return vehiculosMemoria.values().stream().filter(v -> Objects.equals(v.getClienteId(), cid)).toList();
            }
            @Override
            public List<Vehiculo> listarTodos() { return new ArrayList<>(vehiculosMemoria.values()); }
            @Override
            public boolean existePorPlaca(String placa) {
                return vehiculosMemoria.values().stream().anyMatch(v -> v.getPlaca().equalsIgnoreCase(placa));
            }
            @Override
            public void eliminar(Long id) { vehiculosMemoria.remove(id); }
        };

        mecanicoRepo = new MecanicoRepositoryPort() {
            @Override
            public Mecanico guardar(Mecanico m) {
                Long id = m.getId() != null ? m.getId() : (long) (mecanicosMemoria.size() + 1);
                m.setId(id);
                mecanicosMemoria.put(id, m);
                return m;
            }
            @Override
            public Optional<Mecanico> buscarPorId(Long id) { return Optional.ofNullable(mecanicosMemoria.get(id)); }
            @Override
            public Optional<Mecanico> buscarPorUsuarioId(Long uid) {
                return mecanicosMemoria.values().stream().filter(m -> Objects.equals(m.getUsuarioId(), uid)).findFirst();
            }
            @Override
            public List<Mecanico> listarTodos() { return new ArrayList<>(mecanicosMemoria.values()); }
            @Override
            public List<Mecanico> listarActivos() {
                return mecanicosMemoria.values().stream().filter(Mecanico::isActivo).toList();
            }
            @Override
            public List<Mecanico> listarPorEspecialidad(EspecialidadMecanico esp) {
                return mecanicosMemoria.values().stream().filter(m -> m.getEspecialidad() == esp).toList();
            }
            @Override
            public void eliminar(Long id) { mecanicosMemoria.remove(id); }
        };

        repuestoRepo = new RepuestoRepositoryPort() {
            @Override
            public Repuesto guardar(Repuesto r) {
                Long id = r.getId() != null ? r.getId() : (long) (repuestosMemoria.size() + 1);
                r.setId(id);
                repuestosMemoria.put(id, r);
                return r;
            }
            @Override
            public Optional<Repuesto> buscarPorId(Long id) { return Optional.ofNullable(repuestosMemoria.get(id)); }
            @Override
            public Optional<Repuesto> buscarPorCodigoOEM(String oem) {
                return repuestosMemoria.values().stream().filter(r -> r.getCodigoOEM() != null && r.getCodigoOEM().equalsIgnoreCase(oem)).findFirst();
            }
            @Override
            public List<Repuesto> listarTodos() { return new ArrayList<>(repuestosMemoria.values()); }
            @Override
            public List<Repuesto> listarPorCategoria(CategoriaRepuesto cat) {
                return repuestosMemoria.values().stream().filter(r -> r.getCategoria() == cat).toList();
            }
            @Override
            public List<Repuesto> listarBajoStock() {
                return repuestosMemoria.values().stream().filter(Repuesto::isBajoStock).toList();
            }
            @Override
            public List<Repuesto> buscarPorNombre(String term) {
                return repuestosMemoria.values().stream().filter(r -> r.getNombre().toLowerCase().contains(term.toLowerCase())).toList();
            }
            @Override
            public void eliminar(Long id) { repuestosMemoria.remove(id); }
        };

        otRepo = new OrdenTrabajoRepositoryPort() {
            @Override
            public OrdenTrabajo guardar(OrdenTrabajo ot) {
                Long id = ot.getId() != null ? ot.getId() : (long) (otsMemoria.size() + 1);
                ot.setId(id);
                otsMemoria.put(id, ot);
                return ot;
            }
            @Override
            public Optional<OrdenTrabajo> buscarPorId(Long id) { return Optional.ofNullable(otsMemoria.get(id)); }
            @Override
            public Optional<OrdenTrabajo> buscarPorCodigoOT(String cod) {
                return otsMemoria.values().stream().filter(ot -> ot.getCodigoOT().equalsIgnoreCase(cod)).findFirst();
            }
            @Override
            public List<OrdenTrabajo> listarPorVehiculo(Long vid) {
                return otsMemoria.values().stream().filter(ot -> Objects.equals(ot.getVehiculoId(), vid)).toList();
            }
            @Override
            public List<OrdenTrabajo> listarPorPlaca(String placa) {
                return otsMemoria.values().stream().filter(ot -> ot.getPlacaVehiculo().equalsIgnoreCase(placa)).toList();
            }
            @Override
            public List<OrdenTrabajo> listarPorMecanico(Long mid) {
                return otsMemoria.values().stream().filter(ot -> Objects.equals(ot.getMecanicoId(), mid)).toList();
            }
            @Override
            public List<OrdenTrabajo> listarPorEstado(EstadoOrdenTrabajo estado) {
                return otsMemoria.values().stream().filter(ot -> ot.getEstado() == estado).toList();
            }
            @Override
            public List<OrdenTrabajo> listarTodas() { return new ArrayList<>(otsMemoria.values()); }
            @Override
            public long contarPorEstado(EstadoOrdenTrabajo estado) {
                return otsMemoria.values().stream().filter(ot -> ot.getEstado() == estado).count();
            }
            @Override
            public void eliminar(Long id) { otsMemoria.remove(id); }
        };

        clienteService = new ClienteService(clienteRepo);
        vehiculoService = new VehiculoService(vehiculoRepo, clienteRepo);
        mecanicoService = new MecanicoService(mecanicoRepo);
        repuestoService = new RepuestoService(repuestoRepo, org.mockito.Mockito.mock(MovimientoInventarioPort.class));
        otService = new OrdenTrabajoService(otRepo, vehiculoRepo, clienteRepo, mecanicoRepo, repuestoRepo, prefijo -> prefijo + "-TEST-" + java.util.UUID.randomUUID(), org.mockito.Mockito.mock(MovimientoInventarioPort.class));
    }

    @Test
    @DisplayName("Flujo Completo OT: Apertura, Asignación de Técnico, Servicios, Repuestos con Descuento de Stock y Entrega")
    void testFlujoCompletoOrdenTrabajo() {
        // 1. Registrar Cliente
        Cliente cliente = clienteService.registrarCliente("72114455", "Juan", "Perez Gomez", "954123456", "juan@gmail.com", "Av. Parra 123");
        assertNotNull(cliente.getId());
        assertEquals("Juan Perez Gomez", cliente.getNombreCompleto());

        // 2. Registrar Vehículo
        Vehiculo vehiculo = vehiculoService.registrarVehiculo("V7A-123", "Toyota", "Corolla", 2022, "Gris Metálico", 45000, "VIN987654321", cliente.getId());
        assertNotNull(vehiculo.getId());
        assertEquals("V7A-123", vehiculo.getPlaca());

        // 3. Registrar Mecánico
        Mecanico mecanico = mecanicoService.registrarMecanico(1L, "Carlos", "Quispe", EspecialidadMecanico.MECANICA_GENERAL, "988776655", "carlos@taller.com");
        assertTrue(mecanico.isActivo());

        // 4. Registrar Repuesto en Almacén con Stock 10
        Repuesto filtro = repuestoService.registrarRepuesto(
                "OEM-TY-01",
                "Filtro de Aceite Sintético",
                CategoriaRepuesto.FILTROS,
                "Toyota Genuine",
                10,
                3,
                new BigDecimal("45.00"),
                new BigDecimal("25.00"),
                "Estante A-2"
        );
        assertEquals(10, filtro.getStock());
        assertFalse(filtro.isBajoStock());

        // 5. Abrir Orden de Trabajo
        OrdenTrabajo ot = otService.abrirOrden(vehiculo.getId(), "Mantenimiento preventivo de 45,000 km y ruido al frenar", LocalDateTime.now().plusDays(2), "Cliente deja copia de llave");
        assertNotNull(ot.getId());
        assertEquals(EstadoOrdenTrabajo.RECEPCION, ot.getEstado());
        assertEquals("V7A-123", ot.getPlacaVehiculo());
        assertEquals("Juan Perez Gomez", ot.getNombreCliente());

        // 6. Asignar Mecánico -> Estado avanza a DIAGNOSTICO
        ot = otService.asignarMecanico(ot.getId(), mecanico.getId(), "Se confirma desgaste en pastillas y requiere cambio de lubricante");
        assertEquals(EstadoOrdenTrabajo.DIAGNOSTICO, ot.getEstado());
        assertEquals(mecanico.getId(), ot.getMecanicoId());

        // 7. Agregar Servicio de Mano de Obra -> Estado avanza a EN_REPARACION
        ot = otService.agregarServicio(ot.getId(), "Servicio de cambio de aceite y filtro", new BigDecimal("60.00"));
        assertEquals(EstadoOrdenTrabajo.EN_REPARACION, ot.getEstado());
        assertEquals(new BigDecimal("60.00"), ot.getCostoManoObra());
        assertEquals(new BigDecimal("60.00"), ot.getCostoTotal());

        // 8. Agregar 2 unidades del Filtro -> Stock del repuesto se descuenta de 10 a 8
        ot = otService.agregarRepuesto(ot.getId(), filtro.getId(), 2);
        assertEquals(new BigDecimal("90.00"), ot.getTotalRepuestos()); // 2 * 45.00
        assertEquals(new BigDecimal("150.00"), ot.getCostoTotal()); // 60.00 + 90.00

        // Verificar que el stock en el inventario disminuyó a 8
        Repuesto filtroActualizado = repuestoService.obtenerPorId(filtro.getId());
        assertEquals(8, filtroActualizado.getStock());

        // 9. Liquidar y Finalizar OT
        ot = otService.liquidarYFinalizar(ot.getId(), "Mantenimiento culminado exitosamente. Frenos calibrados.");
        assertEquals(EstadoOrdenTrabajo.FINALIZADO, ot.getEstado());

        // 10. Entregar Vehículo al Cliente
        ot = otService.entregarVehiculo(ot.getId());
        assertEquals(EstadoOrdenTrabajo.ENTREGADO, ot.getEstado());
        assertNotNull(ot.getFechaSalida());
        assertTrue(ot.getEstado().isTerminal());
    }

    @Test
    @DisplayName("Regla de Negocio: No permitir consumir más stock del disponible")
    void testStockInsuficienteLanzaExcepcion() {
        Cliente c = clienteService.registrarCliente("12345678", "Pedro", "Alvarez", "999888777", null, null);
        Vehiculo v = vehiculoService.registrarVehiculo("ABC-999", "Nissan", "Sentra", 2020, "Blanco", 30000, null, c.getId());
        Repuesto r = repuestoService.registrarRepuesto("BUJ-01", "Bujía Iridium", CategoriaRepuesto.MOTOR, "NGK", 2, 1, new BigDecimal("35.00"), new BigDecimal("20.00"), "B-1");

        OrdenTrabajo ot = otService.abrirOrden(v.getId(), "Cambio de bujías", null, null);
        Mecanico tecnico = mecanicoService.registrarMecanico(1L, "Carlos", "Quispe", EspecialidadMecanico.MECANICA_GENERAL, "988776655", "carlos@taller.com");
        otService.asignarMecanico(ot.getId(), tecnico.getId(), "Cambio de bujías");

        // Solicitar 4 bujías cuando solo hay 2 en inventario
        ReglaNegocioExcepcion ex = assertThrows(ReglaNegocioExcepcion.class, () -> {
            otService.agregarRepuesto(ot.getId(), r.getId(), 4);
        });
        assertTrue(ex.getMessage().contains("Stock insuficiente"));
    }

    @Test
    @DisplayName("Regla de Negocio: No permitir abrir dos OTs simultáneas sobre un mismo vehículo")
    void testNoPermitirDosOTsActivasEnMismoVehiculo() {
        Cliente c = clienteService.registrarCliente("87654321", "Maria", "Ramos", "944332211", null, null);
        Vehiculo v = vehiculoService.registrarVehiculo("XYZ-888", "Hyundai", "Tucson", 2021, "Rojo", 25000, null, c.getId());

        // Primera OT abierta
        otService.abrirOrden(v.getId(), "Fallo en encendido", null, null);

        // Intentar abrir una segunda OT en el mismo vehículo mientras la primera sigue en curso
        ReglaNegocioExcepcion ex = assertThrows(ReglaNegocioExcepcion.class, () -> {
            otService.abrirOrden(v.getId(), "Revisión de suspensión", null, null);
        });
        assertTrue(ex.getMessage().contains("ya cuenta con una Orden de Trabajo activa"));
    }
}
