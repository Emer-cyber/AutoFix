package com.autofixpro.dominio.puerto.salida;

import com.autofixpro.dominio.modelo.CategoriaRepuesto;
import com.autofixpro.dominio.modelo.Repuesto;
import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida para la persistencia de Repuestos e inventario.
 */
public interface RepuestoRepositoryPort {
    Repuesto guardar(Repuesto repuesto);
    Optional<Repuesto> buscarPorId(Long id);
    Optional<Repuesto> buscarPorCodigoOEM(String codigoOEM);
    List<Repuesto> listarTodos();
    List<Repuesto> listarPorCategoria(CategoriaRepuesto categoria);
    List<Repuesto> listarBajoStock();
    List<Repuesto> buscarPorNombre(String termino);
    void eliminar(Long id);
}
