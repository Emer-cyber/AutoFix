package com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad;

import com.futbolscout.dominio.modelo.EstadoPartido;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "partidos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PartidoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long torneoId;

    private int jornada;

    @Column(nullable = false)
    private Long equipoLocalId;

    @Column(nullable = false)
    private Long equipoVisitanteId;

    private int golesLocal;

    private int golesVisitante;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPartido estado;

    private LocalDateTime fechaHora;
}
