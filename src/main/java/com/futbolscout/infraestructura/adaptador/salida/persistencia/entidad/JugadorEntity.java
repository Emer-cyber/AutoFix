package com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad;

import com.futbolscout.dominio.modelo.PieHabil;
import com.futbolscout.dominio.modelo.PosicionJugador;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "jugadores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JugadorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long equipoId;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellido;

    private int edad;

    private int dorsal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PosicionJugador posicion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PieHabil pieHabil;

    private double estaturaMetros;

    private int goles;

    private int asistencias;

    private int partidosJugados;
}
