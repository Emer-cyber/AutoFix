package com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad;

import com.futbolscout.dominio.modelo.TipoEventoPartido;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "eventos_partido")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EventoPartidoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long partidoId;

    private int minuto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEventoPartido tipo;

    private Long jugadorId;

    private Long equipoId;

    private String detalle;
}
