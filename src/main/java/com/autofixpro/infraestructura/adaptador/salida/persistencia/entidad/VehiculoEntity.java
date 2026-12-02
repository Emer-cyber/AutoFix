package com.autofixpro.infraestructura.adaptador.salida.persistencia.entidad;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "vehiculos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VehiculoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 15)
    private String placa;

    @Column(nullable = false, length = 60)
    private String marca;

    @Column(nullable = false, length = 60)
    private String modelo;

    private Integer anio;

    @Column(length = 40)
    private String color;

    private Integer kilometraje;

    @Column(name = "numero_vin", length = 50)
    private String numeroVin;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(length = 30)
    private String combustible;
}
