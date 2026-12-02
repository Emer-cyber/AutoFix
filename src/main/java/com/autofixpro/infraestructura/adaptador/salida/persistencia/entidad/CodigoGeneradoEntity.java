package com.autofixpro.infraestructura.adaptador.salida.persistencia.entidad;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "codigos_generados")
@Getter
@NoArgsConstructor
public class CodigoGeneradoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 12)
    private String prefijo;
    public CodigoGeneradoEntity(String prefijo) { this.prefijo = prefijo; }
}
