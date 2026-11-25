package com.futbolscout.dominio.excepcion;

public class DominioExcepcion extends RuntimeException {
    public DominioExcepcion(String mensaje) {
        super(mensaje);
    }
}
