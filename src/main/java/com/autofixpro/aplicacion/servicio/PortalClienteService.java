package com.autofixpro.aplicacion.servicio;

import com.autofixpro.dominio.modelo.SeguimientoCliente;
import com.autofixpro.dominio.excepcion.*;
import com.autofixpro.dominio.puerto.entrada.*;

public class PortalClienteService implements PortalClienteUseCase {
    private final VehiculoUseCase vehiculos;
    private final ClienteUseCase clientes;
    private final OrdenTrabajoUseCase ordenes;
    private final CitaTallerUseCase citas;
    public PortalClienteService(VehiculoUseCase vehiculos, ClienteUseCase clientes,
            OrdenTrabajoUseCase ordenes, CitaTallerUseCase citas) {
        this.vehiculos = vehiculos; this.clientes = clientes; this.ordenes = ordenes; this.citas = citas;
    }
    @Override
    public SeguimientoCliente consultar(String placa, String documento) {
        try {
            var vehiculo = vehiculos.buscarPorPlaca(placa);
            var cliente = clientes.obtenerPorId(vehiculo.getClienteId());
            if (documento == null || !cliente.getDniRuc().equals(documento.trim()))
                throw new ReglaNegocioExcepcion("La placa y el documento del titular no coinciden");
            return new SeguimientoCliente(vehiculo, cliente.getNombreCompleto(), cliente.getTelefono(),
                    ordenes.consultarHistorialPorPlaca(placa), citas.listarPorPlaca(placa));
        } catch (RecursoNoEncontradoExcepcion ex) {
            throw new ReglaNegocioExcepcion("La placa y el documento del titular no coinciden");
        }
    }
    @Override
    public Disponibilidad disponibilidad(String placa) {
        try {
            vehiculos.buscarPorPlaca(placa);
            boolean activa = ordenes.consultarHistorialPorPlaca(placa).stream().anyMatch(o -> !o.getEstado().isTerminal());
            return new Disponibilidad(true, activa);
        } catch (RecursoNoEncontradoExcepcion ex) { return new Disponibilidad(false, false); }
    }
    @Override
    public void marcarLeida(Long id, String placa, String documento) {
        var seguimiento = consultar(placa, documento);
        if (seguimiento.citas().stream().noneMatch(c -> c.getId().equals(id)))
            throw new RecursoNoEncontradoExcepcion("Notificación no encontrada");
        citas.marcarLeidaPorCliente(id);
    }
}
