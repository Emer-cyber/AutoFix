package com.futbolscout.aplicacion.servicio;

import com.futbolscout.dominio.excepcion.RecursoNoEncontradoExcepcion;
import com.futbolscout.dominio.excepcion.ReglaNegocioExcepcion;
import com.futbolscout.dominio.modelo.EspecialidadMecanico;
import com.futbolscout.dominio.modelo.Mecanico;
import com.futbolscout.dominio.puerto.entrada.MecanicoUseCase;
import com.futbolscout.dominio.puerto.salida.MecanicoRepositoryPort;

import java.util.List;

/**
 * Servicio de aplicación para la gestión del personal técnico y mecánicos.
 */
public class MecanicoService implements MecanicoUseCase {

    private final MecanicoRepositoryPort mecanicoRepository;

    public MecanicoService(MecanicoRepositoryPort mecanicoRepository) {
        this.mecanicoRepository = mecanicoRepository;
    }

    @Override
    public Mecanico registrarMecanico(Long usuarioId, String nombre, String apellido, EspecialidadMecanico especialidad, String telefono, String email) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("El nombre del mecánico es obligatorio");
        }
        if (apellido == null || apellido.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("El apellido del mecánico es obligatorio");
        }
        if (especialidad == null) {
            throw new ReglaNegocioExcepcion("La especialidad técnica del mecánico es obligatoria");
        }

        Mecanico mecanico = new Mecanico(null, usuarioId, nombre.trim(), apellido.trim(), especialidad, telefono, email, true);
        return mecanicoRepository.guardar(mecanico);
    }

    @Override
    public Mecanico cambiarEstadoActivo(Long id, boolean activo) {
        Mecanico mecanico = obtenerPorId(id);
        mecanico.setActivo(activo);
        return mecanicoRepository.guardar(mecanico);
    }

    @Override
    public Mecanico obtenerPorId(Long id) {
        return mecanicoRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Mecánico no encontrado con ID: " + id));
    }

    @Override
    public Mecanico obtenerPorUsuarioId(Long usuarioId) {
        return mecanicoRepository.buscarPorUsuarioId(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Mecánico no encontrado para el usuario ID: " + usuarioId));
    }

    @Override
    public List<Mecanico> listarTodos() {
        return mecanicoRepository.listarTodos();
    }

    @Override
    public List<Mecanico> listarActivos() {
        return mecanicoRepository.listarActivos();
    }

    @Override
    public List<Mecanico> listarPorEspecialidad(EspecialidadMecanico especialidad) {
        return mecanicoRepository.listarPorEspecialidad(especialidad);
    }
}
