package com.futbolscout.dominio.puerto.entrada;

import com.futbolscout.dominio.modelo.EspecialidadMecanico;
import com.futbolscout.dominio.modelo.Mecanico;
import java.util.List;

/**
 * Caso de uso para la administración del personal técnico.
 */
public interface MecanicoUseCase {
    Mecanico registrarMecanico(Long usuarioId, String nombre, String apellido, EspecialidadMecanico especialidad, String telefono, String email);
    Mecanico cambiarEstadoActivo(Long id, boolean activo);
    Mecanico obtenerPorId(Long id);
    Mecanico obtenerPorUsuarioId(Long usuarioId);
    List<Mecanico> listarTodos();
    List<Mecanico> listarActivos();
    List<Mecanico> listarPorEspecialidad(EspecialidadMecanico especialidad);
}
