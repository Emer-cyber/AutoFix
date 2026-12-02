package com.autofixpro.infraestructura.adaptador.salida.persistencia.entidad;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimientos_inventario", indexes = @Index(name = "idx_movimiento_repuesto", columnList = "repuesto_id,fecha"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class MovimientoInventarioEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "repuesto_id", nullable = false) private Long repuestoId;
    private String nombreRepuesto;
    @Column(nullable = false) private String tipo;
    private int cantidad;
    private int stockAnterior;
    private int stockPosterior;
    private Long ordenTrabajoId;
    private String motivo;
    @Column(nullable = false) private LocalDateTime fecha;
    private String usuario;
}
