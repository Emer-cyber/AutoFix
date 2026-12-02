package com.autofixpro.dominio.puerto.entrada;

import com.autofixpro.dominio.modelo.CitaTaller;
import com.autofixpro.dominio.modelo.EstadoCita;

import java.time.LocalDate;
import java.util.List;

public interface CitaTallerUseCase {
    CitaTaller solicitarCita(String placa, String motivoFalla, LocalDate fechaDeseada, String turnoDeseado,
                             String nombreCliente, String telefono, String marca, String modelo,
                             Integer anio, Integer kilometraje, String combustible, String documento);
    com.autofixpro.dominio.modelo.OrdenTrabajo atenderCita(Long id);
    CitaTaller confirmarEnFecha(Long id, java.time.LocalDate fecha, String horaConfirmada, String mensajeRespuesta);
    CitaTaller confirmarCita(Long id, String horaConfirmada, String mensajeRespuesta);
    CitaTaller rechazarCita(Long id, String motivoRechazo);
    CitaTaller marcarLeidaPorCliente(Long id);
    CitaTaller obtenerPorId(Long id);
    List<CitaTaller> listarPorPlaca(String placa);
    List<CitaTaller> listarPorEstado(EstadoCita estado);
    List<CitaTaller> listarPendientes();
    List<CitaTaller> listarTodas();
}
