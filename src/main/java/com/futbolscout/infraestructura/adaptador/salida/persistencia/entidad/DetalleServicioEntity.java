package com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "ot_servicios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DetalleServicioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "orden_trabajo_id", nullable = false)
    private Long ordenTrabajoId;

    @Column(nullable = false, length = 200)
    private String descripcion;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal costo;
}
