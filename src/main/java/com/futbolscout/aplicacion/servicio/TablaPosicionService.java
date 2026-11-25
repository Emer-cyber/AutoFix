package com.futbolscout.aplicacion.servicio;

import com.futbolscout.dominio.excepcion.RecursoNoEncontradoExcepcion;
import com.futbolscout.dominio.modelo.EntradaTablaPosicion;
import com.futbolscout.dominio.modelo.Equipo;
import com.futbolscout.dominio.modelo.EstadoPartido;
import com.futbolscout.dominio.modelo.Partido;
import com.futbolscout.dominio.modelo.Torneo;
import com.futbolscout.dominio.puerto.entrada.TablaPosicionUseCase;
import com.futbolscout.dominio.puerto.salida.EquipoRepositoryPort;
import com.futbolscout.dominio.puerto.salida.PartidoRepositoryPort;
import com.futbolscout.dominio.puerto.salida.TablaPosicionRepositoryPort;
import com.futbolscout.dominio.puerto.salida.TorneoRepositoryPort;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TablaPosicionService implements TablaPosicionUseCase {

    private final TablaPosicionRepositoryPort tablaPosicionRepository;
    private final PartidoRepositoryPort partidoRepository;
    private final EquipoRepositoryPort equipoRepository;
    private final TorneoRepositoryPort torneoRepository;

    public TablaPosicionService(TablaPosicionRepositoryPort tablaPosicionRepository,
                                PartidoRepositoryPort partidoRepository,
                                EquipoRepositoryPort equipoRepository,
                                TorneoRepositoryPort torneoRepository) {
        this.tablaPosicionRepository = tablaPosicionRepository;
        this.partidoRepository = partidoRepository;
        this.equipoRepository = equipoRepository;
        this.torneoRepository = torneoRepository;
    }

    @Override
    public List<EntradaTablaPosicion> obtenerTablaPorTorneo(Long torneoId) {
        List<EntradaTablaPosicion> tabla = tablaPosicionRepository.listarPorTorneoIdOrdenado(torneoId);
        if (tabla.isEmpty()) {
            return recalcularTabla(torneoId);
        }
        return tabla;
    }

    @Override
    public List<EntradaTablaPosicion> recalcularTabla(Long torneoId) {
        Torneo torneo = torneoRepository.buscarPorId(torneoId)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Torneo no encontrado con ID: " + torneoId));

        List<Long> equiposIds = torneo.getEquiposIds();
        Map<Long, EntradaTablaPosicion> tablaMap = new HashMap<>();

        // Inicializar o resetear cada equipo participante
        for (Long equipoId : equiposIds) {
            String nombreEquipo = equipoRepository.buscarPorId(equipoId)
                    .map(Equipo::getNombre)
                    .orElse("Equipo " + equipoId);

            EntradaTablaPosicion entrada = tablaPosicionRepository.buscarPorTorneoIdYEquipoId(torneoId, equipoId)
                    .orElse(EntradaTablaPosicion.inicial(torneoId, equipoId, nombreEquipo));

            entrada.reiniciarEstadisticas();
            tablaMap.put(equipoId, entrada);
        }

        // Obtener todos los partidos del torneo y procesar resultados de partidos jugados o en curso
        List<Partido> partidos = partidoRepository.listarPorTorneoId(torneoId);
        for (Partido p : partidos) {
            if (p.getEstado() == EstadoPartido.EN_JUEGO || p.getEstado() == EstadoPartido.FINALIZADO) {
                EntradaTablaPosicion local = tablaMap.get(p.getEquipoLocalId());
                EntradaTablaPosicion visitante = tablaMap.get(p.getEquipoVisitanteId());

                if (local != null && visitante != null) {
                    local.registrarResultado(p.getGolesLocal(), p.getGolesVisitante());
                    visitante.registrarResultado(p.getGolesVisitante(), p.getGolesLocal());
                }
            }
        }

        // Ordenar según criterios oficiales de fútbol:
        // 1. Puntos descendente
        // 2. Diferencia de goles descendente
        // 3. Goles a favor descendente
        // 4. Goles en contra ascendente
        List<EntradaTablaPosicion> listaOrdenada = new ArrayList<>(tablaMap.values());
        listaOrdenada.sort(
                Comparator.comparingInt(EntradaTablaPosicion::getPuntos).reversed()
                        .thenComparing(Comparator.comparingInt(EntradaTablaPosicion::getDiferenciaGoles).reversed())
                        .thenComparing(Comparator.comparingInt(EntradaTablaPosicion::getGolesAFavor).reversed())
                        .thenComparingInt(EntradaTablaPosicion::getGolesEnContra)
        );

        return tablaPosicionRepository.guardarTodas(listaOrdenada);
    }
}
