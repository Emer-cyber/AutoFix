package com.autofixpro.infraestructura.adaptador.salida.persistencia.adaptador;

import com.autofixpro.dominio.modelo.MovimientoInventario;
import com.autofixpro.dominio.puerto.salida.MovimientoInventarioPort;
import com.autofixpro.infraestructura.adaptador.salida.persistencia.entidad.MovimientoInventarioEntity;
import com.autofixpro.infraestructura.adaptador.salida.persistencia.repositorio.MovimientoInventarioRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class MovimientoInventarioAdapter implements MovimientoInventarioPort {
    private final MovimientoInventarioRepository repository;
    public MovimientoInventarioAdapter(MovimientoInventarioRepository repository) { this.repository = repository; }
    @Override
    public MovimientoInventario registrar(MovimientoInventario m) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        String usuario = auth != null && auth.isAuthenticated() ? auth.getName() : "sistema";
        return dominio(repository.save(new MovimientoInventarioEntity(null, m.repuestoId(), m.nombreRepuesto(),
                m.tipo(), m.cantidad(), m.stockAnterior(), m.stockPosterior(), m.ordenTrabajoId(),
                m.motivo(), m.fecha(), usuario)));
    }
    @Override
    public List<MovimientoInventario> listarPorRepuesto(Long id) {
        return repository.findTop200ByRepuestoIdOrderByFechaDescIdDesc(id).stream().map(this::dominio).toList();
    }
    private MovimientoInventario dominio(MovimientoInventarioEntity m) {
        return new MovimientoInventario(m.getId(), m.getRepuestoId(), m.getNombreRepuesto(), m.getTipo(),
                m.getCantidad(), m.getStockAnterior(), m.getStockPosterior(), m.getOrdenTrabajoId(),
                m.getMotivo(), m.getFecha(), m.getUsuario());
    }
}
