package com.autofixpro.dominio.puerto.salida;

import com.autofixpro.dominio.modelo.CitaTaller;
import com.autofixpro.dominio.modelo.EstadoCita;

import java.util.List;
import java.util.Optional;

public interface CitaTallerRepositoryPort {
    CitaTaller guardar(CitaTaller cita);
    Optional<CitaTaller> buscarPorId(Long id);
    Optional<CitaTaller> buscarPorCodigoTicket(String codigoTicket);
    List<CitaTaller> listarPorPlaca(String placa);
    List<CitaTaller> listarPorEstado(EstadoCita estado);
    List<CitaTaller> listarTodas();
}
