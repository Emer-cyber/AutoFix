package com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad;

import com.futbolscout.dominio.modelo.EstadoTorneo;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "torneos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TorneoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    private String categoria;

    private LocalDate fechaInicio;

    private LocalDate fechaFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoTorneo estado;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "torneo_equipos", joinColumns = @JoinColumn(name = "torneo_id"))
    @Column(name = "equipo_id")
    private List<Long> equiposIds = new ArrayList<>();
}
