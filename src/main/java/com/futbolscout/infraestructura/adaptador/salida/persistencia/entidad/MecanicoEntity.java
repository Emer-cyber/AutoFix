package com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad;

import com.futbolscout.dominio.modelo.EspecialidadMecanico;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "mecanicos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MecanicoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellido;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private EspecialidadMecanico especialidad;

    @Column(length = 30)
    private String telefono;

    @Column(length = 100)
    private String email;

    @Column(nullable = false)
    private boolean activo;
}
