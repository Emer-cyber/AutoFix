package com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tabla_posiciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TablaPosicionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long torneoId;

    @Column(nullable = false)
    private Long equipoId;

    @Column(nullable = false)
    private String nombreEquipo;

    private int partidosJugados;

    private int partidosGanados;

    private int partidosEmpatados;

    private int partidosPerdidos;

    private int golesAFavor;

    private int golesEnContra;

    private int diferenciaGoles;

    private int puntos;
}
