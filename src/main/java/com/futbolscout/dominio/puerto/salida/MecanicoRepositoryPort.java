package com.futbolscout.dominio.puerto.salida;

import com.futbolscout.dominio.modelo.EspecialidadMecanico;
import com.futbolscout.dominio.modelo.Mecanico;
import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida para la persistencia de Mecánicos.
 */
public interface MecanicoRepositoryPort {
    Mecanico guardar(Mecanico mecanico);
    Optional<Mecanico> buscarPorId(Long id);
    Optional<Mecanico> buscarPorUsuarioId(Long usuarioId);
    List<Mecanico> listarTodos();
    List<Mecanico> listarActivos();
    List<Mecanico> listarPorEspecialidad(EspecialidadMecanico especialidad);
    void eliminar(Long id);
}
