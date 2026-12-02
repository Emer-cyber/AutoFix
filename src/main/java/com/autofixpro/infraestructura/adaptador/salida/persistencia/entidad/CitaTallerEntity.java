package com.autofixpro.infraestructura.adaptador.salida.persistencia.entidad;

import com.autofixpro.dominio.modelo.EstadoCita;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "citas_taller")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CitaTallerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_ticket", nullable = false, unique = true, length = 30)
    private String codigoTicket;

    @Column(nullable = false, length = 15)
    private String placa;

    @Column(name = "vehiculo_id")
    private Long vehiculoId;

    @Column(name = "vehiculo_descripcion", length = 120)
    private String vehiculoDescripcion;

    @Column(name = "cliente_id")
    private Long clienteId;

    @Column(name = "nombre_cliente", length = 120)
    private String nombreCliente;

    @Column(name = "telefono_contacto", length = 30)
    private String telefonoContacto;

    @Column(name = "motivo_falla", columnDefinition = "TEXT")
    private String motivoFalla;

    @Column(name = "fecha_solicitud", nullable = false)
    private LocalDateTime fechaSolicitud;

    @Column(name = "fecha_deseada")
    private LocalDate fechaDeseada;

    @Column(name = "turno_deseado", length = 30)
    private String turnoDeseado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoCita estado;

    @Column(name = "fecha_confirmada")
    private LocalDateTime fechaConfirmada;

    @Column(name = "hora_confirmada", length = 30)
    private String horaConfirmada;

    @Column(name = "mensaje_respuesta", columnDefinition = "TEXT")
    private String mensajeRespuesta;

    @Column(name = "leida_por_cliente", nullable = false)
    private boolean leidaPorCliente = false;

    private Long ordenTrabajoId;
}
