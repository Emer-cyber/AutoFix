package com.futbolscout.aplicacion.servicio;

import com.futbolscout.dominio.excepcion.RecursoNoEncontradoExcepcion;
import com.futbolscout.dominio.excepcion.ReglaNegocioExcepcion;
import com.futbolscout.dominio.modelo.EntradaListaSeguimiento;
import com.futbolscout.dominio.modelo.Jugador;
import com.futbolscout.dominio.modelo.PosicionJugador;
import com.futbolscout.dominio.modelo.Rol;
import com.futbolscout.dominio.modelo.Usuario;
import com.futbolscout.dominio.puerto.entrada.VisoriaUseCase;
import com.futbolscout.dominio.puerto.salida.JugadorRepositoryPort;
import com.futbolscout.dominio.puerto.salida.ListaSeguimientoRepositoryPort;
import com.futbolscout.dominio.puerto.salida.UsuarioRepositoryPort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class VisoriaService implements VisoriaUseCase {

    private final JugadorRepositoryPort jugadorRepository;
    private final ListaSeguimientoRepositoryPort listaSeguimientoRepository;
    private final UsuarioRepositoryPort usuarioRepository;

    public VisoriaService(JugadorRepositoryPort jugadorRepository,
                          ListaSeguimientoRepositoryPort listaSeguimientoRepository,
                          UsuarioRepositoryPort usuarioRepository) {
        this.jugadorRepository = jugadorRepository;
        this.listaSeguimientoRepository = listaSeguimientoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public List<Jugador> buscarTalentos(PosicionJugador posicion, Integer edadMinima, Integer edadMaxima, Integer golesMinimos) {
        return jugadorRepository.filtrar(posicion, edadMinima, edadMaxima, golesMinimos);
    }

    @Override
    public EntradaListaSeguimiento agregarJugadorASeguimiento(Long visorId, Long jugadorId, int calificacion, String notas) {
        Usuario visor = usuarioRepository.buscarPorId(visorId)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Visor no encontrado con ID: " + visorId));

        if (visor.getRol() != Rol.VISOR && visor.getRol() != Rol.ORGANIZADOR) {
            throw new ReglaNegocioExcepcion("El usuario con ID " + visorId + " no tiene permisos de Visor");
        }

        jugadorRepository.buscarPorId(jugadorId)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Jugador no encontrado con ID: " + jugadorId));

        Optional<EntradaListaSeguimiento> existente = listaSeguimientoRepository.buscarPorVisorIdYJugadorId(visorId, jugadorId);

        if (existente.isPresent()) {
            EntradaListaSeguimiento entrada = existente.get();
            entrada.actualizarNotas(calificacion, notas);
            return listaSeguimientoRepository.guardar(entrada);
        } else {
            EntradaListaSeguimiento nuevaEntrada = new EntradaListaSeguimiento(
                    null,
                    visorId,
                    jugadorId,
                    calificacion,
                    notas,
                    LocalDateTime.now()
            );
            return listaSeguimientoRepository.guardar(nuevaEntrada);
        }
    }

    @Override
    public List<EntradaListaSeguimiento> obtenerListaSeguimiento(Long visorId) {
        return listaSeguimientoRepository.listarPorVisorId(visorId);
    }

    @Override
    public void removerDeSeguimiento(Long visorId, Long jugadorId) {
        listaSeguimientoRepository.eliminar(visorId, jugadorId);
    }
}
