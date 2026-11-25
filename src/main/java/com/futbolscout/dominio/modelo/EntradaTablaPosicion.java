package com.futbolscout.dominio.modelo;

public class EntradaTablaPosicion {
    private final Long id;
    private final Long torneoId;
    private final Long equipoId;
    private final String nombreEquipo;
    private int partidosJugados;
    private int partidosGanados;
    private int partidosEmpatados;
    private int partidosPerdidos;
    private int golesAFavor;
    private int golesEnContra;
    private int diferenciaGoles;
    private int puntos;

    public EntradaTablaPosicion(Long id, Long torneoId, Long equipoId, String nombreEquipo,
                                int partidosJugados, int partidosGanados, int partidosEmpatados,
                                int partidosPerdidos, int golesAFavor, int golesEnContra,
                                int diferenciaGoles, int puntos) {
        this.id = id;
        this.torneoId = torneoId;
        this.equipoId = equipoId;
        this.nombreEquipo = nombreEquipo != null ? nombreEquipo : "Equipo " + equipoId;
        this.partidosJugados = partidosJugados;
        this.partidosGanados = partidosGanados;
        this.partidosEmpatados = partidosEmpatados;
        this.partidosPerdidos = partidosPerdidos;
        this.golesAFavor = golesAFavor;
        this.golesEnContra = golesEnContra;
        this.diferenciaGoles = diferenciaGoles;
        this.puntos = puntos;
    }

    public static EntradaTablaPosicion inicial(Long torneoId, Long equipoId, String nombreEquipo) {
        return new EntradaTablaPosicion(null, torneoId, equipoId, nombreEquipo, 0, 0, 0, 0, 0, 0, 0, 0);
    }

    public void registrarResultado(int gf, int gc) {
        this.partidosJugados++;
        this.golesAFavor += gf;
        this.golesEnContra += gc;
        this.diferenciaGoles = this.golesAFavor - this.golesEnContra;

        if (gf > gc) {
            this.partidosGanados++;
            this.puntos += 3;
        } else if (gf == gc) {
            this.partidosEmpatados++;
            this.puntos += 1;
        } else {
            this.partidosPerdidos++;
        }
    }

    public void reiniciarEstadisticas() {
        this.partidosJugados = 0;
        this.partidosGanados = 0;
        this.partidosEmpatados = 0;
        this.partidosPerdidos = 0;
        this.golesAFavor = 0;
        this.golesEnContra = 0;
        this.diferenciaGoles = 0;
        this.puntos = 0;
    }

    public Long getId() {
        return id;
    }

    public Long getTorneoId() {
        return torneoId;
    }

    public Long getEquipoId() {
        return equipoId;
    }

    public String getNombreEquipo() {
        return nombreEquipo;
    }

    public int getPartidosJugados() {
        return partidosJugados;
    }

    public int getPartidosGanados() {
        return partidosGanados;
    }

    public int getPartidosEmpatados() {
        return partidosEmpatados;
    }

    public int getPartidosPerdidos() {
        return partidosPerdidos;
    }

    public int getGolesAFavor() {
        return golesAFavor;
    }

    public int getGolesEnContra() {
        return golesEnContra;
    }

    public int getDiferenciaGoles() {
        return diferenciaGoles;
    }

    public int getPuntos() {
        return puntos;
    }
}
