package com.futbolscout.infraestructura.adaptador.salida.seguridad;

import com.futbolscout.dominio.puerto.salida.CifradorPasswordPort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BCryptPasswordEncoderAdapter implements CifradorPasswordPort {

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public String cifrar(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    @Override
    public boolean coincide(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    public PasswordEncoder getPasswordEncoder() {
        return passwordEncoder;
    }
}
