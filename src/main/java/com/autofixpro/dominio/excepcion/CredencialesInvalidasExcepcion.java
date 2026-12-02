package com.autofixpro.dominio.excepcion;

public class CredencialesInvalidasExcepcion extends RuntimeException {
    public CredencialesInvalidasExcepcion() { super("Credenciales inválidas o cuenta inactiva"); }
}
