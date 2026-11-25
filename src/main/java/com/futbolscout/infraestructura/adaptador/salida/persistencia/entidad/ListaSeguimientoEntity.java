package com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "lista_seguimiento", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"visorId", "jugadorId"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ListaSeguimientoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long visorId;

    @Column(nullable = false)
    private Long jugadorId;

    private int calificacionRendimiento;

    @Column(length = 1000)
    private String notasScout;

    private LocalDateTime fechaRegistro;
}
