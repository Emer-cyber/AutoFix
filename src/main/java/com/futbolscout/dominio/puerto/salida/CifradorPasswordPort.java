package com.futbolscout.dominio.puerto.salida;

public interface CifradorPasswordPort {
    String cifrar(String rawPassword);
    boolean coincide(String rawPassword, String encodedPassword);
}
