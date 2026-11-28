package com.futbolscout.aplicacion.servicio;

import com.futbolscout.dominio.excepcion.RecursoNoEncontradoExcepcion;
import com.futbolscout.dominio.excepcion.ReglaNegocioExcepcion;
import com.futbolscout.dominio.modelo.*;
import com.futbolscout.dominio.puerto.entrada.CitaTallerUseCase;
import com.futbolscout.dominio.puerto.entrada.ClienteUseCase;
import com.futbolscout.dominio.puerto.entrada.VehiculoUseCase;
import com.futbolscout.dominio.puerto.salida.CitaTallerRepositoryPort;
import com.futbolscout.dominio.puerto.salida.OrdenTrabajoRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class CitaTallerService implements CitaTallerUseCase {

    private static final AtomicInteger SECUENCIA_TICKET = new AtomicInteger(101);

    private final CitaTallerRepositoryPort citaRepository;
    private final VehiculoUseCase vehiculoUseCase;
    private final ClienteUseCase clienteUseCase;
    private final OrdenTrabajoRepositoryPort ordenTrabajoRepository;

    public CitaTallerService(CitaTallerRepositoryPort citaRepository,
                             VehiculoUseCase vehiculoUseCase,
                             ClienteUseCase clienteUseCase,
                             OrdenTrabajoRepositoryPort ordenTrabajoRepository) {
        this.citaRepository = citaRepository;
        this.vehiculoUseCase = vehiculoUseCase;
        this.clienteUseCase = clienteUseCase;
        this.ordenTrabajoRepository = ordenTrabajoRepository;
    }

    private synchronized String generarCodigoTicket() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMM"));
        return "CITA-" + timestamp + "-" + SECUENCIA_TICKET.getAndIncrement();
    }

    @Transactional
    @Override
    public CitaTaller solicitarCita(String placa, String motivoFalla, LocalDate fechaDeseada, String turnoDeseado,
                                    String nombreCliente, String telefono, String marca, String modelo,
                                    Integer anio, Integer kilometraje, String combustible) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("La placa del vehículo es obligatoria para agendar una cita.");
        }
        String placaLimpia = placa.trim().toUpperCase();

        if (motivoFalla == null || motivoFalla.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("Debe indicar el motivo o síntoma de la visita al taller.");
        }

        Vehiculo vehiculo = null;
        try {
            vehiculo = vehiculoUseCase.buscarPorPlaca(placaLimpia);
        } catch (Exception ignored) {
            // Vehículo no registrado aún
        }

        Cliente cliente = null;

        if (vehiculo != null) {
            // 1. Regla: Validar que no tenga una orden activa en taller
            List<OrdenTrabajo> ots = ordenTrabajoRepository.listarPorVehiculo(vehiculo.getId());
            boolean tieneActiva = ots.stream().anyMatch(ot -> !ot.getEstado().isTerminal());
            if (tieneActiva) {
                throw new ReglaNegocioExcepcion("El vehículo con placa " + placaLimpia + " ya cuenta con una reparación en curso en el taller. No es posible agendar otra cita hasta su entrega.");
            }

            try {
                cliente = clienteUseCase.obtenerPorId(vehiculo.getClienteId());
            } catch (Exception ignored) {}
        } else {
            // 2. Placa nueva: Registrar Cliente y Vehículo
            if (nombreCliente == null || nombreCliente.trim().isEmpty()) {
                throw new ReglaNegocioExcepcion("Al ser un vehículo nuevo, ingrese el nombre del propietario.");
            }
            if (telefono == null || telefono.trim().isEmpty()) {
                throw new ReglaNegocioExcepcion("Ingrese un número de teléfono de contacto.");
            }
            if (marca == null || marca.trim().isEmpty()) {
                marca = "Auto / Particular";
            }
            if (modelo == null || modelo.trim().isEmpty()) {
                modelo = "Modelo Estándar";
            }

            String dniGenerado = "DNI" + (System.currentTimeMillis() % 100000000);
            cliente = clienteUseCase.registrarCliente(
                    dniGenerado,
                    nombreCliente.trim(),
                    "",
                    telefono.trim(),
                    "",
                    "Arequipa"
            );

            vehiculo = vehiculoUseCase.registrarVehiculo(
                    placaLimpia,
                    marca.trim(),
                    modelo.trim(),
                    anio != null ? anio : 2022,
                    "Blanco",
                    kilometraje != null ? kilometraje : 0,
                    "VIN-" + placaLimpia,
                    cliente.getId()
            );
        }

        String descVehiculo = (vehiculo != null) ?
                vehiculo.getMarca() + " " + vehiculo.getModelo() :
                ((marca != null ? marca : "") + " " + (modelo != null ? modelo : "")).trim();

        String nombreTitular = (cliente != null) ?
                cliente.getNombreCompleto() :
                (nombreCliente != null ? nombreCliente.trim() : "Cliente Propietario");

        String telefonoTitular = (telefono != null && !telefono.isBlank()) ?
                telefono.trim() :
                (cliente != null ? cliente.getTelefono() : "---");

        CitaTaller nuevaCita = new CitaTaller(
                null,
                generarCodigoTicket(),
                placaLimpia,
                vehiculo != null ? vehiculo.getId() : null,
                descVehiculo,
                cliente != null ? cliente.getId() : null,
                nombreTitular,
                telefonoTitular,
                motivoFalla.trim(),
                LocalDateTime.now(),
                fechaDeseada != null ? fechaDeseada : LocalDate.now().plusDays(1),
                turnoDeseado != null ? turnoDeseado.trim().toUpperCase() : "MAÑANA",
                EstadoCita.PENDIENTE,
                null,
                null,
                "Tu solicitud ha sido recibida por el taller y está pendiente de confirmación.",
                false
        );

        return citaRepository.guardar(nuevaCita);
    }

    @Transactional
    @Override
    public CitaTaller confirmarCita(Long id, String horaConfirmada, String mensajeRespuesta) {
        CitaTaller cita = obtenerPorId(id);
        cita.setEstado(EstadoCita.CONFIRMADA);
        cita.setFechaConfirmada(LocalDateTime.now());

        String horaFinal = (horaConfirmada != null && !horaConfirmada.trim().isEmpty()) ?
                horaConfirmada.trim() : "10:00 AM";
        cita.setHoraConfirmada(horaFinal);

        String fechaTxt = (cita.getFechaDeseada() != null) ?
                cita.getFechaDeseada().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "Fecha confirmada";

        String msg = (mensajeRespuesta != null && !mensajeRespuesta.trim().isEmpty()) ?
                mensajeRespuesta.trim() :
                "¡Cita Confirmada! Tu cita para el vehículo " + cita.getPlaca() + " ha sido aceptada para el " +
                        fechaTxt + " a las " + horaFinal + ". Por favor acércate a la recepción del taller.";

        cita.setMensajeRespuesta(msg);
        cita.setLeidaPorCliente(false);

        return citaRepository.guardar(cita);
    }

    @Transactional
    @Override
    public CitaTaller rechazarCita(Long id, String motivoRechazo) {
        CitaTaller cita = obtenerPorId(id);
        cita.setEstado(EstadoCita.RECHAZADA);

        String msg = (motivoRechazo != null && !motivoRechazo.trim().isEmpty()) ?
                motivoRechazo.trim() :
                "Lo sentimos, el taller se encuentra a máxima capacidad en el turno solicitado para el vehículo " +
                        cita.getPlaca() + ". Por favor agenda una nueva fecha.";

        cita.setMensajeRespuesta(msg);
        cita.setLeidaPorCliente(false);

        return citaRepository.guardar(cita);
    }

    @Transactional
    @Override
    public CitaTaller marcarLeidaPorCliente(Long id) {
        CitaTaller cita = obtenerPorId(id);
        cita.setLeidaPorCliente(true);
        return citaRepository.guardar(cita);
    }

    @Override
    public CitaTaller obtenerPorId(Long id) {
        return citaRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Solicitud de cita no encontrada con ID: " + id));
    }

    @Override
    public List<CitaTaller> listarPorPlaca(String placa) {
        if (placa == null || placa.trim().isEmpty()) {
            return List.of();
        }
        return citaRepository.listarPorPlaca(placa.trim().toUpperCase());
    }

    @Override
    public List<CitaTaller> listarPorEstado(EstadoCita estado) {
        return citaRepository.listarPorEstado(estado);
    }

    @Override
    public List<CitaTaller> listarPendientes() {
        return citaRepository.listarPorEstado(EstadoCita.PENDIENTE);
    }

    @Override
    public List<CitaTaller> listarTodas() {
        return citaRepository.listarTodas();
    }
}
