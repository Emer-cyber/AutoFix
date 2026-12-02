package com.autofixpro.infraestructura.configuracion;

import com.autofixpro.aplicacion.servicio.*;
import com.autofixpro.dominio.puerto.entrada.*;
import com.autofixpro.dominio.puerto.salida.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/** Composición de adaptadores y núcleo puro; cada caso de uso es una unidad transaccional. */
@Configuration
public class BeanConfig {
    private final PlatformTransactionManager manager;
    public BeanConfig(PlatformTransactionManager manager) { this.manager = manager; }
    private <T> T transaccion(Class<T> contrato, T servicio) {
        return CasosDeUsoTransaccionales.envolver(contrato, servicio, manager);
    }
    @Bean public AutenticacionUseCase autenticacionUseCase(UsuarioRepositoryPort usuarios, CifradorPasswordPort cifrador, ProveedorTokenPort token) {
        return transaccion(AutenticacionUseCase.class, new AutenticacionService(usuarios, cifrador, token));
    }
    @Bean public ClienteUseCase clienteUseCase(ClienteRepositoryPort clientes) {
        return transaccion(ClienteUseCase.class, new ClienteService(clientes));
    }
    @Bean public VehiculoUseCase vehiculoUseCase(VehiculoRepositoryPort vehiculos, ClienteRepositoryPort clientes) {
        return transaccion(VehiculoUseCase.class, new VehiculoService(vehiculos, clientes));
    }
    @Bean public MecanicoUseCase mecanicoUseCase(MecanicoRepositoryPort mecanicos) {
        return transaccion(MecanicoUseCase.class, new MecanicoService(mecanicos));
    }
    @Bean public RepuestoUseCase repuestoUseCase(RepuestoRepositoryPort repuestos, MovimientoInventarioPort movimientos) {
        return transaccion(RepuestoUseCase.class, new RepuestoService(repuestos, movimientos));
    }
    @Bean public OrdenTrabajoUseCase ordenTrabajoUseCase(OrdenTrabajoRepositoryPort ordenes, VehiculoRepositoryPort vehiculos,
            ClienteRepositoryPort clientes, MecanicoRepositoryPort mecanicos, RepuestoRepositoryPort repuestos,
            GeneradorCodigoPort codigos, MovimientoInventarioPort movimientos) {
        return transaccion(OrdenTrabajoUseCase.class, new OrdenTrabajoService(ordenes, vehiculos, clientes, mecanicos, repuestos, codigos, movimientos));
    }
    @Bean public CitaTallerUseCase citaTallerUseCase(CitaTallerRepositoryPort citas, VehiculoUseCase vehiculos,
            ClienteUseCase clientes, OrdenTrabajoRepositoryPort repositorioOrdenes, GeneradorCodigoPort codigos, OrdenTrabajoUseCase ordenes) {
        return transaccion(CitaTallerUseCase.class, new CitaTallerService(citas, vehiculos, clientes, repositorioOrdenes, codigos, ordenes));
    }
    @Bean public PortalClienteUseCase portalClienteUseCase(VehiculoUseCase vehiculos, ClienteUseCase clientes,
            OrdenTrabajoUseCase ordenes, CitaTallerUseCase citas) {
        return transaccion(PortalClienteUseCase.class, new PortalClienteService(vehiculos, clientes, ordenes, citas));
    }
}
