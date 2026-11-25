package com.futbolscout.dominio.modelo;

import com.futbolscout.dominio.excepcion.ReglaNegocioExcepcion;

public class Jugador {
    private final Long id;
    private final Long equipoId;
    private final String nombre;
    private final String apellido;
    private final int edad;
    private final int dorsal;
    private final PosicionJugador posicion;
    private final PieHabil pieHabil;
    private final double estaturaMetros;
    private int goles;
    private int asistencias;
    private int partidosJugados;

    public Jugador(Long id, Long equipoId, String nombre, String apellido, int edad, int dorsal,
                   PosicionJugador posicion, PieHabil pieHabil, double estaturaMetros,
                   int goles, int asistencias, int partidosJugados) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("El nombre del jugador no puede estar vacío");
        }
        if (apellido == null || apellido.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("El apellido del jugador no puede estar vacío");
        }
        if (edad < 10 || edad > 60) {
            throw new ReglaNegocioExcepcion("La edad del jugador debe estar entre 10 y 60 años");
        }
        if (dorsal < 1 || dorsal > 99) {
            throw new ReglaNegocioExcepcion("El dorsal del jugador debe estar entre 1 y 99");
        }
        this.id = id;
        this.equipoId = equipoId;
        this.nombre = nombre.trim();
        this.apellido = apellido.trim();
        this.edad = edad;
        this.dorsal = dorsal;
        this.posicion = posicion != null ? posicion : PosicionJugador.DELANTERO;
        this.pieHabil = pieHabil != null ? pieHabil : PieHabil.DERECHO;
        this.estaturaMetros = estaturaMetros > 0 ? estaturaMetros : 1.75;
        this.goles = Math.max(0, goles);
        this.asistencias = Math.max(0, asistencias);
        this.partidosJugados = Math.max(0, partidosJugados);
    }

    public void registrarGol() {
        this.goles++;
    }

    public void registrarAsistencia() {
        this.asistencias++;
    }

    public void registrarPartidoJugado() {
        this.partidosJugados++;
    }

    public Long getId() {
        return id;
    }

    public Long getEquipoId() {
        return equipoId;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    public int getEdad() {
        return edad;
    }

    public int getDorsal() {
        return dorsal;
    }

    public PosicionJugador getPosicion() {
        return posicion;
    }

    public PieHabil getPieHabil() {
        return pieHabil;
    }

    public double getEstaturaMetros() {
        return estaturaMetros;
    }

    public int getGoles() {
        return goles;
    }

    public int getAsistencias() {
        return asistencias;
    }

    public int getPartidosJugados() {
        return partidosJugados;
    }
}
