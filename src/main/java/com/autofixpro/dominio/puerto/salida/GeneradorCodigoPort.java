package com.autofixpro.dominio.puerto.salida;

/** Genera referencias únicas que sobreviven al reinicio de la aplicación. */
public interface GeneradorCodigoPort {
    String generar(String prefijo);
}
