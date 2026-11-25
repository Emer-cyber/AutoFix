package com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador;

import com.futbolscout.dominio.modelo.Jugador;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.JugadorEntity;

public class JugadorMapper {

    public static JugadorEntity aEntidad(Jugador dominio) {
        if (dominio == null) return null;
        return new JugadorEntity(
                dominio.getId(),
                dominio.getEquipoId(),
                dominio.getNombre(),
                dominio.getApellido(),
                dominio.getEdad(),
                dominio.getDorsal(),
                dominio.getPosicion(),
                dominio.getPieHabil(),
                dominio.getEstaturaMetros(),
                dominio.getGoles(),
                dominio.getAsistencias(),
                dominio.getPartidosJugados()
        );
    }

    public static Jugador aDominio(JugadorEntity entidad) {
        if (entidad == null) return null;
        return new Jugador(
                entidad.getId(),
                entidad.getEquipoId(),
                entidad.getNombre(),
                entidad.getApellido(),
                entidad.getEdad(),
                entidad.getDorsal(),
                entidad.getPosicion(),
                entidad.getPieHabil(),
                entidad.getEstaturaMetros(),
                entidad.getGoles(),
                entidad.getAsistencias(),
                entidad.getPartidosJugados()
        );
    }
}
