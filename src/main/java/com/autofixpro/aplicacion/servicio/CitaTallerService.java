package com.autofixpro.aplicacion.servicio;

import com.autofixpro.dominio.excepcion.RecursoNoEncontradoExcepcion;
import com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion;
import com.autofixpro.dominio.modelo.*;
import com.autofixpro.dominio.puerto.entrada.CitaTallerUseCase;
import com.autofixpro.dominio.puerto.entrada.ClienteUseCase;
import com.autofixpro.dominio.puerto.entrada.VehiculoUseCase;
import com.autofixpro.dominio.puerto.salida.CitaTallerRepositoryPort;
import com.autofixpro.dominio.puerto.salida.OrdenTrabajoRepositoryPort;
import com.autofixpro.dominio.puerto.salida.GeneradorCodigoPort;
import com.autofixpro.dominio.puerto.entrada.OrdenTrabajoUseCase;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.LocalTime;
import java.util.List;


public class CitaTallerService implements CitaTallerUseCase {

    private final GeneradorCodigoPort generadorCodigo;
    private final OrdenTrabajoUseCase ordenes;

    private final CitaTallerRepositoryPort citaRepository;
    private final VehiculoUseCase vehiculoUseCase;
    private final ClienteUseCase clienteUseCase;
    private final OrdenTrabajoRepositoryPort ordenTrabajoRepository;

    public CitaTallerService(CitaTallerRepositoryPort citaRepository,
                             VehiculoUseCase vehiculoUseCase,
                             ClienteUseCase clienteUseCase,
                             OrdenTrabajoRepositoryPort ordenTrabajoRepository, GeneradorCodigoPort generadorCodigo, OrdenTrabajoUseCase ordenes) {
        this.citaRepository = citaRepository;
        this.vehiculoUseCase = vehiculoUseCase;
        this.clienteUseCase = clienteUseCase;
        this.ordenTrabajoRepository = ordenTrabajoRepository;
        this.generadorCodigo = generadorCodigo;
        this.ordenes = ordenes;
    }

    @Override
    public CitaTaller solicitarCita(String placa, String motivoFalla, LocalDate fechaDeseada, String turnoDeseado,
                                    String nombreCliente, String telefono, String marca, String modelo,
                                    Integer anio, Integer kilometraje, String combustible, String documento) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("La placa del vehículo es obligatoria para agendar una cita.");
        }
        String placaLimpia = placa.trim().toUpperCase();

        if (motivoFalla == null || motivoFalla.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("Debe indicar el motivo o síntoma de la visita al taller.");
        }

        if (fechaDeseada != null && fechaDeseada.isBefore(LocalDate.now()))
            throw new ReglaNegocioExcepcion("La fecha solicitada no puede estar en el pasado");
        if (documento == null || !documento.matches("\\d{8}|\\d{11}"))
            throw new ReglaNegocioExcepcion("Ingrese el DNI de 8 dígitos o RUC de 11 dígitos del titular");
        Vehiculo vehiculo = null;
        try {
            vehiculo = vehiculoUseCase.buscarPorPlaca(placaLimpia);
        } catch (RecursoNoEncontradoExcepcion ignored) {
            // Vehículo no registrado aún
        }

        boolean citaActiva = citaRepository.listarPorPlaca(placaLimpia).stream()
                .anyMatch(c -> c.getEstado() == EstadoCita.PENDIENTE || c.getEstado() == EstadoCita.CONFIRMADA);
        if (citaActiva) throw new ReglaNegocioExcepcion("El vehículo ya tiene una cita pendiente o confirmada");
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
            } catch (RecursoNoEncontradoExcepcion ignored) {
                throw new ReglaNegocioExcepcion("No se pudo identificar al titular del vehículo");
            }
            if (!cliente.getDniRuc().equals(documento))
                throw new ReglaNegocioExcepcion("La placa y el documento del titular no coinciden");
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

            try { cliente = clienteUseCase.obtenerPorDniRuc(documento); }
            catch (RecursoNoEncontradoExcepcion ex) {
                cliente = clienteUseCase.registrarCliente(documento, nombreCliente.trim(), "", telefono.trim(), "", "Arequipa");
            }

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
            if (combustible != null) vehiculo = vehiculoUseCase.actualizarCombustible(vehiculo.getId(), combustible);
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
                generadorCodigo.generar("CITA"),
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

    @Override
    public CitaTaller confirmarCita(Long id, String horaConfirmada, String mensajeRespuesta) {
        return confirmarEnFecha(id, null, horaConfirmada, mensajeRespuesta);
    }

    @Override
    public CitaTaller confirmarEnFecha(Long id, LocalDate fecha, String horaConfirmada, String mensajeRespuesta) {
        CitaTaller cita = obtenerPorId(id);
        if (fecha != null) cita.setFechaDeseada(fecha);
        if (cita.getEstado() != EstadoCita.PENDIENTE)
            throw new ReglaNegocioExcepcion("Solo se puede confirmar una solicitud pendiente");
        if (cita.getFechaDeseada().isBefore(LocalDate.now()))
            throw new ReglaNegocioExcepcion("La solicitud está vencida. Registre una nueva fecha de atención");
        cita.setEstado(EstadoCita.CONFIRMADA);

        String horaFinal = (horaConfirmada != null && !horaConfirmada.trim().isEmpty()) ?
                horaConfirmada.trim() : "10:00";
        LocalTime hora;
        try { hora = LocalTime.parse(horaFinal); }
        catch (java.time.format.DateTimeParseException ex) { throw new ReglaNegocioExcepcion("Ingrese una hora en formato HH:mm, por ejemplo 10:30"); }
        cita.setHoraConfirmada(hora.toString());
        cita.setFechaConfirmada(cita.getFechaDeseada().atTime(hora));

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

    @Override
    public CitaTaller rechazarCita(Long id, String motivoRechazo) {
        CitaTaller cita = obtenerPorId(id);
        if (cita.getEstado() != EstadoCita.PENDIENTE && cita.getEstado() != EstadoCita.CONFIRMADA)
            throw new ReglaNegocioExcepcion("La cita ya está cerrada");
        cita.setEstado(EstadoCita.RECHAZADA);

        String msg = (motivoRechazo != null && !motivoRechazo.trim().isEmpty()) ?
                motivoRechazo.trim() :
                "Lo sentimos, el taller se encuentra a máxima capacidad en el turno solicitado para el vehículo " +
                        cita.getPlaca() + ". Por favor agenda una nueva fecha.";

        cita.setMensajeRespuesta(msg);
        cita.setLeidaPorCliente(false);

        return citaRepository.guardar(cita);
    }

    @Override
    public OrdenTrabajo atenderCita(Long id) {
        CitaTaller cita = obtenerPorId(id);
        if (cita.getEstado() == EstadoCita.ATENDIDA && cita.getOrdenTrabajoId() != null)
            return ordenes.obtenerPorId(cita.getOrdenTrabajoId());
        if (cita.getEstado() != EstadoCita.CONFIRMADA)
            throw new ReglaNegocioExcepcion("Confirme la cita antes de abrir su orden de trabajo");
        OrdenTrabajo orden = ordenes.abrirOrden(cita.getVehiculoId(), cita.getMotivoFalla(), null,
                "Recepción desde cita " + cita.getCodigoTicket());
        cita.setEstado(EstadoCita.ATENDIDA);
        cita.setOrdenTrabajoId(orden.getId());
        cita.setMensajeRespuesta("Vehículo recibido en taller. Orden " + orden.getCodigoOT());
        cita.setLeidaPorCliente(false);
        citaRepository.guardar(cita);
        return orden;
    }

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
