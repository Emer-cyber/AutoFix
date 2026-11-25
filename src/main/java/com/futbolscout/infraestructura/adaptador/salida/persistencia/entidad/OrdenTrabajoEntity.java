package com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad;

import com.futbolscout.dominio.modelo.EstadoOrdenTrabajo;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ordenes_trabajo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrdenTrabajoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_ot", unique = true, nullable = false, length = 30)
    private String codigoOT;

    @Column(name = "vehiculo_id", nullable = false)
    private Long vehiculoId;

    @Column(name = "placa_vehiculo", length = 20)
    private String placaVehiculo;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(name = "nombre_cliente", length = 150)
    private String nombreCliente;

    @Column(name = "mecanico_id")
    private Long mecanicoId;

    @Column(name = "nombre_mecanico", length = 150)
    private String nombreMecanico;

    @Column(name = "fecha_ingreso", nullable = false)
    private LocalDateTime fechaIngreso;

    @Column(name = "fecha_estimada_entrega")
    private LocalDateTime fechaEstimadaEntrega;

    @Column(name = "fecha_salida")
    private LocalDateTime fechaSalida;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private EstadoOrdenTrabajo estado;

    @Column(name = "falla_reportada", columnDefinition = "TEXT")
    private String fallaReportada;

    @Column(name = "diagnostico_tecnico", columnDefinition = "TEXT")
    private String diagnosticoTecnico;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "costo_mano_obra", precision = 10, scale = 2)
    private BigDecimal costoManoObra;

    @Column(name = "total_repuestos", precision = 10, scale = 2)
    private BigDecimal totalRepuestos;

    @Column(name = "costo_total", precision = 10, scale = 2)
    private BigDecimal costoTotal;
}
