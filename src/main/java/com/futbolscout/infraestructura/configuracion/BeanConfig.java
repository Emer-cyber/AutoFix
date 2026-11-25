package com.futbolscout.infraestructura.configuracion;

import com.futbolscout.aplicacion.servicio.*;
import com.futbolscout.dominio.puerto.entrada.*;
import com.futbolscout.dominio.puerto.salida.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Conecta las piezas de la Arquitectura Hexagonal.
 * Los servicios de aplicacion se instancian explicitamente aqui con 'new',
 * entregandoles sus adaptadores correspondientes sin acoplar la logica a Spring.
 */
@Configuration
public class BeanConfig {

    @Bean
    public TablaPosicionUseCase tablaPosicionUseCase(
            TablaPosicionRepositoryPort tablaPosicionRepository,
            PartidoRepositoryPort partidoRepository,
            EquipoRepositoryPort equipoRepository,
            TorneoRepositoryPort torneoRepository) {
        return new TablaPosicionService(tablaPosicionRepository, partidoRepository, equipoRepository, torneoRepository);
    }

    @Bean
    public TorneoUseCase torneoUseCase(
            TorneoRepositoryPort torneoRepository,
            EquipoRepositoryPort equipoRepository,
            PartidoRepositoryPort partidoRepository,
            TablaPosicionRepositoryPort tablaPosicionRepository) {
        return new TorneoService(torneoRepository, equipoRepository, partidoRepository, tablaPosicionRepository);
    }

    @Bean
    public PartidoUseCase partidoUseCase(
            PartidoRepositoryPort partidoRepository,
            EventoPartidoRepositoryPort eventoPartidoRepository,
            JugadorRepositoryPort jugadorRepository,
            TablaPosicionUseCase tablaPosicionUseCase) {
        return new PartidoService(partidoRepository, eventoPartidoRepository, jugadorRepository, tablaPosicionUseCase);
    }

    @Bean
    public VisoriaUseCase visoriaUseCase(
            JugadorRepositoryPort jugadorRepository,
            ListaSeguimientoRepositoryPort listaSeguimientoRepository,
            UsuarioRepositoryPort usuarioRepository) {
        return new VisoriaService(jugadorRepository, listaSeguimientoRepository, usuarioRepository);
    }

    @Bean
    public AutenticacionUseCase autenticacionUseCase(
            UsuarioRepositoryPort usuarioRepository,
            CifradorPasswordPort cifradorPassword,
            ProveedorTokenPort proveedorToken) {
        return new AutenticacionService(usuarioRepository, cifradorPassword, proveedorToken);
    }

    // ==========================================
    // AUTOFIX PRO - TALLER MECÁNICO (FASE 2)
    // ==========================================

    @Bean
    public ClienteUseCase clienteUseCase(ClienteRepositoryPort clienteRepository) {
        return new ClienteService(clienteRepository);
    }

    @Bean
    public VehiculoUseCase vehiculoUseCase(
            VehiculoRepositoryPort vehiculoRepository,
            ClienteRepositoryPort clienteRepository) {
        return new VehiculoService(vehiculoRepository, clienteRepository);
    }

    @Bean
    public MecanicoUseCase mecanicoUseCase(MecanicoRepositoryPort mecanicoRepository) {
        return new MecanicoService(mecanicoRepository);
    }

    @Bean
    public RepuestoUseCase repuestoUseCase(RepuestoRepositoryPort repuestoRepository) {
        return new RepuestoService(repuestoRepository);
    }

    @Bean
    public OrdenTrabajoUseCase ordenTrabajoUseCase(
            OrdenTrabajoRepositoryPort ordenTrabajoRepository,
            VehiculoRepositoryPort vehiculoRepository,
            ClienteRepositoryPort clienteRepository,
            MecanicoRepositoryPort mecanicoRepository,
            RepuestoRepositoryPort repuestoRepository) {
        return new OrdenTrabajoService(ordenTrabajoRepository, vehiculoRepository, clienteRepository, mecanicoRepository, repuestoRepository);
    }
}
