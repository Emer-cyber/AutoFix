package com.autofixpro.dominio.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Modelo de dominio puro para Citas y Solicitudes de Visita al Taller.
 */
public class CitaTaller {
    private Long ordenTrabajoId;
    public Long getOrdenTrabajoId() { return ordenTrabajoId; }
    public void setOrdenTrabajoId(Long id) { this.ordenTrabajoId = id; }
    private Long id;
    private String codigoTicket;
    private String placa;
    private Long vehiculoId;
    private String vehiculoDescripcion;
    private Long clienteId;
    private String nombreCliente;
    private String telefonoContacto;
    private String motivoFalla;
    private LocalDateTime fechaSolicitud;
    private LocalDate fechaDeseada;
    private String turnoDeseado;
    private EstadoCita estado;
    private LocalDateTime fechaConfirmada;
    private String horaConfirmada;
    private String mensajeRespuesta;
    private boolean leidaPorCliente;

    public CitaTaller() {
        this.fechaSolicitud = LocalDateTime.now();
        this.estado = EstadoCita.PENDIENTE;
        this.leidaPorCliente = false;
    }

    public CitaTaller(Long id, String codigoTicket, String placa, Long vehiculoId, String vehiculoDescripcion,
                      Long clienteId, String nombreCliente, String telefonoContacto, String motivoFalla,
                      LocalDateTime fechaSolicitud, LocalDate fechaDeseada, String turnoDeseado,
                      EstadoCita estado, LocalDateTime fechaConfirmada, String horaConfirmada,
                      String mensajeRespuesta, boolean leidaPorCliente) {
        this.id = id;
        this.codigoTicket = codigoTicket;
        this.placa = (placa != null) ? placa.toUpperCase().trim() : null;
        this.vehiculoId = vehiculoId;
        this.vehiculoDescripcion = vehiculoDescripcion;
        this.clienteId = clienteId;
        this.nombreCliente = nombreCliente;
        this.telefonoContacto = telefonoContacto;
        this.motivoFalla = motivoFalla;
        this.fechaSolicitud = (fechaSolicitud != null) ? fechaSolicitud : LocalDateTime.now();
        this.fechaDeseada = fechaDeseada;
        this.turnoDeseado = turnoDeseado;
        this.estado = (estado != null) ? estado : EstadoCita.PENDIENTE;
        this.fechaConfirmada = fechaConfirmada;
        this.horaConfirmada = horaConfirmada;
        this.mensajeRespuesta = mensajeRespuesta;
        this.leidaPorCliente = leidaPorCliente;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigoTicket() {
        return codigoTicket;
    }

    public void setCodigoTicket(String codigoTicket) {
        this.codigoTicket = codigoTicket;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = (placa != null) ? placa.toUpperCase().trim() : null;
    }

    public Long getVehiculoId() {
        return vehiculoId;
    }

    public void setVehiculoId(Long vehiculoId) {
        this.vehiculoId = vehiculoId;
    }

    public String getVehiculoDescripcion() {
        return vehiculoDescripcion;
    }

    public void setVehiculoDescripcion(String vehiculoDescripcion) {
        this.vehiculoDescripcion = vehiculoDescripcion;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getTelefonoContacto() {
        return telefonoContacto;
    }

    public void setTelefonoContacto(String telefonoContacto) {
        this.telefonoContacto = telefonoContacto;
    }

    public String getMotivoFalla() {
        return motivoFalla;
    }

    public void setMotivoFalla(String motivoFalla) {
        this.motivoFalla = motivoFalla;
    }

    public LocalDateTime getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(LocalDateTime fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public LocalDate getFechaDeseada() {
        return fechaDeseada;
    }

    public void setFechaDeseada(LocalDate fechaDeseada) {
        this.fechaDeseada = fechaDeseada;
    }

    public String getTurnoDeseado() {
        return turnoDeseado;
    }

    public void setTurnoDeseado(String turnoDeseado) {
        this.turnoDeseado = turnoDeseado;
    }

    public EstadoCita getEstado() {
        return estado;
    }

    public void setEstado(EstadoCita estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaConfirmada() {
        return fechaConfirmada;
    }

    public void setFechaConfirmada(LocalDateTime fechaConfirmada) {
        this.fechaConfirmada = fechaConfirmada;
    }

    public String getHoraConfirmada() {
        return horaConfirmada;
    }

    public void setHoraConfirmada(String horaConfirmada) {
        this.horaConfirmada = horaConfirmada;
    }

    public String getMensajeRespuesta() {
        return mensajeRespuesta;
    }

    public void setMensajeRespuesta(String mensajeRespuesta) {
        this.mensajeRespuesta = mensajeRespuesta;
    }

    public boolean isLeidaPorCliente() {
        return leidaPorCliente;
    }

    public void setLeidaPorCliente(boolean leidaPorCliente) {
        this.leidaPorCliente = leidaPorCliente;
    }
}
