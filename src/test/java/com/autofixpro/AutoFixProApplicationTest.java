package com.autofixpro;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:autofixpro-test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
class AutoFixProApplicationTest {
    @Autowired private com.autofixpro.dominio.puerto.entrada.ClienteUseCase clientes;
    @Autowired private com.autofixpro.dominio.puerto.entrada.VehiculoUseCase vehiculos;
    @Autowired private com.autofixpro.dominio.puerto.entrada.OrdenTrabajoUseCase ordenes;
    @Autowired private com.autofixpro.dominio.puerto.entrada.RepuestoUseCase repuestos;
    @Autowired private com.autofixpro.dominio.puerto.entrada.MecanicoUseCase mecanicos;
    @Autowired private com.autofixpro.dominio.puerto.entrada.CitaTallerUseCase citas;
    @Autowired private com.autofixpro.infraestructura.adaptador.salida.persistencia.repositorio.CodigoGeneradoRepository codigos;
    @org.springframework.boot.test.mock.mockito.SpyBean
    private com.autofixpro.infraestructura.adaptador.salida.persistencia.adaptador.MovimientoInventarioAdapter movimientos;
    private static final java.util.concurrent.atomic.AtomicInteger SECUENCIA = new java.util.concurrent.atomic.AtomicInteger(200);

    private com.autofixpro.dominio.modelo.Vehiculo nuevoVehiculo() {
        int numero = SECUENCIA.incrementAndGet();
        var cliente = clientes.registrarCliente(String.format("%08d", 80000000 + numero), "Cliente Prueba", "Integración", "954123890", "", "Arequipa");
        return vehiculos.registrarCompleto(String.format("T%02d-%03d", numero % 100, numero), "Toyota", "Corolla", 2021, "Blanco", 70000, null, cliente.getId(), "Gasolina");
    }
    private com.autofixpro.dominio.modelo.OrdenTrabajo nuevaOrden() {
        var vehiculo = nuevoVehiculo();
        return ordenes.abrirOrden(vehiculo.getId(), "Mantenimiento de prueba", null, "Integración");
    }
    private com.autofixpro.dominio.modelo.Repuesto nuevoRepuesto(int stock) {
        return repuestos.registrarRepuesto("TEST-" + java.util.UUID.randomUUID(), "Filtro de prueba",
            com.autofixpro.dominio.modelo.CategoriaRepuesto.FILTROS, "Prueba", stock, 1,
            new java.math.BigDecimal("25.00"), new java.math.BigDecimal("10.00"), "A-01");
    }


    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void documentacionExponeSoloLosModulosDelTaller() throws Exception {
        String response = mockMvc.perform(get("/api-docs"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode document = objectMapper.readTree(response);
        Set<String> modules = new TreeSet<>();
        document.path("paths").fieldNames().forEachRemaining(path -> modules.add(path.split("/")[3]));
        assertEquals(Set.of("autenticacion", "clientes", "vehiculos", "mecanicos", "repuestos",
                "ordenes-trabajo", "citas", "portal"), modules);
        Set<String> roles = new TreeSet<>();
        document.at("/components/schemas/RegistroRequestDTO/properties/rol/enum")
                .forEach(role -> roles.add(role.asText()));
        assertEquals(Set.of("ADMIN", "JEFE_TALLER", "MECANICO", "CAJERO", "CLIENTE"), roles);
    }

    @Test
    void usuariosDelTallerPuedenIniciarSesion() throws Exception {
        for (String[] account : new String[][] {
                {"admin", "admin123", "ADMIN"},
                {"mecanico", "mecanico123", "MECANICO"},
                {"cajero", "cajero123", "CAJERO"}
        }) {
            mockMvc.perform(post("/api/v1/autenticacion/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    java.util.Map.of("username", account[0], "password", account[1]))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.rol").value(account[2]))
                    .andExpect(jsonPath("$.token").isNotEmpty());
        }
    }

    @Test
    void modulosDelTallerRespondenConLaAplicacionCompleta() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
        for (String module : Set.of("clientes", "vehiculos", "mecanicos", "repuestos", "ordenes-trabajo", "citas")) {
            String response = mockMvc.perform(get("/api/v1/" + module).with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin").roles("ADMIN")))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();
            assertTrue(objectMapper.readTree(response).isArray(), module);
        }
    }

    @Test
    void operacionesInternasRequierenSesion() throws Exception {
        for (String module : Set.of("clientes", "vehiculos", "mecanicos", "repuestos", "ordenes-trabajo", "citas"))
            mockMvc.perform(get("/api/v1/" + module)).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/ordenes-trabajo").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void permisosSeAplicanEnServidor() throws Exception {
        mockMvc.perform(post("/api/v1/repuestos/1/ingreso-stock")
            .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("mecanico").roles("MECANICO"))
            .contentType(MediaType.APPLICATION_JSON).content("{\"cantidad\":1}")).andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/ordenes-trabajo/1/servicios")
            .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("cajero").roles("CAJERO"))
            .contentType(MediaType.APPLICATION_JSON).content("{\"descripcion\":\"Prueba\",\"costo\":10}")).andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/autenticacion/usuarios").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void registroPublicoNoPermitePrivilegiosNiDevuelveHash() throws Exception {
        String base = "{\"username\":\"cliente_integracion\",\"password\":\"prueba123\",\"nombreCompleto\":\"Cliente Prueba\",\"email\":\"integracion@example.com\",\"rol\":\"%s\"}";
        mockMvc.perform(post("/api/v1/autenticacion/registro").contentType(MediaType.APPLICATION_JSON).content(base.formatted("ADMIN")))
            .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/autenticacion/registro").contentType(MediaType.APPLICATION_JSON).content(base.formatted("CLIENTE")))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.rol").value("CLIENTE"))
            .andExpect(jsonPath("$.passwordHash").doesNotExist());
        mockMvc.perform(get("/api/v1/autenticacion/perfil")
            .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin").roles("ADMIN")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void portalVerificaDocumentoAntesDeEntregarHistorial() throws Exception {
        mockMvc.perform(post("/api/v1/portal/seguimiento").contentType(MediaType.APPLICATION_JSON)
            .content("{\"placa\":\"V7A-456\",\"documento\":\"00000000\"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.vehiculo").doesNotExist());
        mockMvc.perform(post("/api/v1/portal/seguimiento").contentType(MediaType.APPLICATION_JSON)
            .content("{\"placa\":\"V7A-456\",\"documento\":\"72458912\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.vehiculo.placa").value("V7A-456"))
            .andExpect(jsonPath("$.ordenes").isArray());
    }

    @Test
    void kilometrajeNoPuedeDisminuirPorNingunaOperacion() {
        var vehiculo = nuevoVehiculo();
        org.junit.jupiter.api.Assertions.assertThrows(com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion.class,
            () -> vehiculos.actualizarVehiculo(vehiculo.getId(), "Toyota", "Corolla", 2021, "Rojo", 1000, null));
        org.junit.jupiter.api.Assertions.assertThrows(com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion.class,
            () -> vehiculos.actualizarKilometraje(vehiculo.getId(), 1000));
        assertEquals(70000, vehiculos.obtenerPorId(vehiculo.getId()).getKilometraje());
    }

    @Test
    void combustibleInvalidoRevierteRegistroCompleto() {
        int numero = SECUENCIA.incrementAndGet();
        var cliente = clientes.registrarCliente(String.format("%08d", 80000000+numero), "Prueba", "", "954123890", "", "");
        String placa = String.format("T%02d-%03d", numero%100, numero);
        org.junit.jupiter.api.Assertions.assertThrows(com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion.class,
            () -> vehiculos.registrarCompleto(placa, "Toyota", "Corolla", 2021, "Blanco", 0, null, cliente.getId(), "Inválido"));
        org.junit.jupiter.api.Assertions.assertThrows(com.autofixpro.dominio.excepcion.RecursoNoEncontradoExcepcion.class,
            () -> vehiculos.buscarPorPlaca(placa));
    }

    @Test
    void citaSeConvierteEnUnaSolaOrdenYConservaCombustible() {
        int numero = SECUENCIA.incrementAndGet();
        var cita = citas.solicitarCita(String.format("T%02d-%03d",numero%100,numero), "Cambio de aceite",
            java.time.LocalDate.now().plusDays(2), "MAÑANA", "Rosa Prueba", "954123890", "Kia", "Rio", 2022, 12000, "GNV", String.format("%08d",80000000+numero));
        assertEquals("GNV", vehiculos.obtenerPorId(cita.getVehiculoId()).getCombustible());
        org.junit.jupiter.api.Assertions.assertThrows(com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion.class, () -> citas.atenderCita(cita.getId()));
        org.junit.jupiter.api.Assertions.assertThrows(com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion.class, () -> citas.confirmarCita(cita.getId(), "hora inválida", ""));
        citas.confirmarCita(cita.getId(), "10:30", "Lo esperamos");
        var orden = citas.atenderCita(cita.getId());
        assertEquals(orden.getId(), citas.atenderCita(cita.getId()).getId());
        assertEquals(com.autofixpro.dominio.modelo.EstadoCita.ATENDIDA, citas.obtenerPorId(cita.getId()).getEstado());
        assertEquals(orden.getId(), citas.obtenerPorId(cita.getId()).getOrdenTrabajoId());
    }

    @Test
    void noSeAceptanCitasDuplicadasNiFechasPasadas() {
        var vehiculo = nuevoVehiculo();
        String documento = clientes.obtenerPorId(vehiculo.getClienteId()).getDniRuc();
        org.junit.jupiter.api.Assertions.assertThrows(com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion.class,
            () -> citas.solicitarCita(vehiculo.getPlaca(), "Prueba", java.time.LocalDate.now().minusDays(1), "MAÑANA", null,null,null,null,null,null,null,documento));
        citas.solicitarCita(vehiculo.getPlaca(), "Prueba", java.time.LocalDate.now().plusDays(1), "MAÑANA", null,null,null,null,null,null,null,documento);
        org.junit.jupiter.api.Assertions.assertThrows(com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion.class,
            () -> citas.solicitarCita(vehiculo.getPlaca(), "Duplicada", java.time.LocalDate.now().plusDays(1), "MAÑANA", null,null,null,null,null,null,null,documento));
    }

    @Test
    void noSeEntregaAntesDeFinalizarNiSeCobranServiciosTrasElCierre() {
        var orden = nuevaOrden();
        org.junit.jupiter.api.Assertions.assertThrows(com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion.class, () -> ordenes.entregarVehiculo(orden.getId()));
        ordenes.asignarMecanico(orden.getId(), mecanicos.listarTodos().getFirst().getId(), "Diagnóstico");
        ordenes.agregarServicio(orden.getId(), "Servicio", new java.math.BigDecimal("50"));
        ordenes.liquidarYFinalizar(orden.getId(), "Trabajo terminado");
        org.junit.jupiter.api.Assertions.assertThrows(com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion.class,
            () -> ordenes.agregarServicio(orden.getId(), "Cargo tardío", new java.math.BigDecimal("10")));
        var entregada = ordenes.entregarVehiculo(orden.getId());
        var fechaPersistida = ordenes.obtenerPorId(entregada.getId()).getFechaSalida();
        assertEquals(fechaPersistida, ordenes.entregarVehiculo(orden.getId()).getFechaSalida());
    }

    @Test
    void apiRechazaServiciosYRepuestosSinTecnicoSinModificarOrdenNiStock() throws Exception {
        var orden = nuevaOrden();
        var repuesto = nuevoRepuesto(5);
        int movimientosAntes = repuestos.listarMovimientos(repuesto.getId()).size();
        for (var entrada : java.util.Map.of(
                "servicios", "{\"descripcion\":\"Servicio de prueba\",\"costo\":20}",
                "repuestos", "{\"repuestoId\":" + repuesto.getId() + ",\"cantidad\":1}").entrySet()) {
            mockMvc.perform(post("/api/v1/ordenes-trabajo/" + orden.getId() + "/" + entrada.getKey())
                    .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin").roles("ADMIN"))
                    .contentType(MediaType.APPLICATION_JSON).content(entrada.getValue()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Debe asignar un técnico antes de agregar servicios o repuestos"));
        }
        var sinCambios = ordenes.obtenerPorId(orden.getId());
        assertEquals(com.autofixpro.dominio.modelo.EstadoOrdenTrabajo.RECEPCION, sinCambios.getEstado());
        org.junit.jupiter.api.Assertions.assertNull(sinCambios.getMecanicoId());
        assertTrue(sinCambios.getServicios().isEmpty());
        assertTrue(sinCambios.getRepuestosUsados().isEmpty());
        assertEquals(0, sinCambios.getCostoTotal().signum());
        assertEquals(5, repuestos.obtenerPorId(repuesto.getId()).getStock());
        assertEquals(movimientosAntes, repuestos.listarMovimientos(repuesto.getId()).size());

        ordenes.asignarMecanico(orden.getId(), mecanicos.listarTodos().getFirst().getId(), "Diagnóstico");
        ordenes.agregarServicio(orden.getId(), "Servicio autorizado", new java.math.BigDecimal("20"));
        var reparacion = ordenes.agregarRepuesto(orden.getId(), repuesto.getId(), 1);
        assertEquals(com.autofixpro.dominio.modelo.EstadoOrdenTrabajo.EN_REPARACION, reparacion.getEstado());
        assertEquals(0, new java.math.BigDecimal("45").compareTo(reparacion.getCostoTotal()));
        assertEquals(4, repuestos.obtenerPorId(repuesto.getId()).getStock());
        assertEquals(movimientosAntes + 1, repuestos.listarMovimientos(repuesto.getId()).size());
    }

    @Test
    void falloEnAuditoriaRevierteStockYOrden() {
        var orden = nuevaOrden(); var repuesto = nuevoRepuesto(5);
        ordenes.asignarMecanico(orden.getId(), mecanicos.listarTodos().getFirst().getId(), "Diagnóstico");
        org.mockito.Mockito.doThrow(new IllegalStateException("Fallo simulado de persistencia"))
            .when(movimientos).registrar(org.mockito.ArgumentMatchers.any());
        org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class,
            () -> ordenes.agregarRepuesto(orden.getId(), repuesto.getId(), 2));
        assertEquals(5, repuestos.obtenerPorId(repuesto.getId()).getStock());
        assertTrue(ordenes.obtenerPorId(orden.getId()).getRepuestosUsados().isEmpty());
    }

    @Test
    void consumosSimultaneosNoVendenDosVecesLaUltimaUnidad() throws Exception {
        var primera = nuevaOrden(); var segunda = nuevaOrden(); var repuesto = nuevoRepuesto(1);
        for (var orden : java.util.List.of(primera, segunda))
            ordenes.asignarMecanico(orden.getId(), mecanicos.listarTodos().getFirst().getId(), "Diagnóstico");
        var listos = new java.util.concurrent.CountDownLatch(1);
        try (var executor = java.util.concurrent.Executors.newFixedThreadPool(2)) {
            var tareas = java.util.stream.Stream.of(primera, segunda).map(orden -> executor.submit(() -> {
                listos.await();
                try { ordenes.agregarRepuesto(orden.getId(), repuesto.getId(), 1); return true; }
                catch (com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion ex) { return false; }
            })).toList();
            listos.countDown(); int exitos = 0;
            for (var tarea : tareas) if (tarea.get(15, java.util.concurrent.TimeUnit.SECONDS)) exitos++;
            assertEquals(1, exitos);
        }
        assertEquals(0, repuestos.obtenerPorId(repuesto.getId()).getStock());
        assertEquals(1, repuestos.listarMovimientos(repuesto.getId()).stream().filter(m -> m.tipo().equals("CONSUMO_OT")).count());
    }

    @Test
    void codigosPersistenAlReconstruirElGenerador() {
        var primero = new com.autofixpro.infraestructura.adaptador.salida.persistencia.adaptador.GeneradorCodigoAdapter(codigos).generar("OT");
        var segundo = new com.autofixpro.infraestructura.adaptador.salida.persistencia.adaptador.GeneradorCodigoAdapter(codigos).generar("OT");
        org.junit.jupiter.api.Assertions.assertNotEquals(primero, segundo);
    }

    @Test
    void nucleoNoDependeDeSpringNiDeInfraestructura() throws Exception {
        for (String capa : Set.of("dominio", "aplicacion")) {
            try (var paths = java.nio.file.Files.walk(java.nio.file.Path.of("src/main/java/com/autofixpro/" + capa))) {
                for (var path : paths.filter(p -> p.toString().endsWith(".java")).toList()) {
                    String source = java.nio.file.Files.readString(path);
                    assertTrue(!source.contains("import org.springframework") && !source.contains("import jakarta.") && !source.contains("import com.autofixpro.infraestructura"), path.toString());
                }
            }
        }
    }
    @Test
    void credencialesInvalidasYTokenManipuladoDevuelven401() throws Exception {
        mockMvc.perform(post("/api/v1/autenticacion/login").contentType(MediaType.APPLICATION_JSON)
            .content("{\"username\":\"admin\",\"password\":\"incorrecta\"}")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/clientes").header("Authorization", "Bearer token-invalido"))
            .andExpect(status().isUnauthorized());
    }
}
