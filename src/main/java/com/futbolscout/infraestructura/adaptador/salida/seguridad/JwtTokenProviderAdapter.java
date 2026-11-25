package com.futbolscout.infraestructura.adaptador.salida.seguridad;

import com.futbolscout.dominio.modelo.Usuario;
import com.futbolscout.dominio.puerto.salida.ProveedorTokenPort;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtTokenProviderAdapter implements ProveedorTokenPort {

    private final SecretKey key;
    private final long expiracionMs;

    public JwtTokenProviderAdapter(
            @Value("${seguridad.jwt.clave-secreta}") String claveSecreta,
            @Value("${seguridad.jwt.expiracion-ms:86400000}") long expiracionMs) {
        this.key = Keys.hmacShaKeyFor(claveSecreta.getBytes(StandardCharsets.UTF_8));
        this.expiracionMs = expiracionMs;
    }

    @Override
    public String generarToken(Usuario usuario) {
        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + expiracionMs);

        return Jwts.builder()
                .subject(usuario.getUsername())
                .claim("userId", usuario.getId())
                .claim("rol", usuario.getRol().name())
                .claim("nombreCompleto", usuario.getNombreCompleto())
                .issuedAt(ahora)
                .expiration(expiracion)
                .signWith(key)
                .compact();
    }

    @Override
    public String extraerUsername(String token) {
        return obtenerClaims(token).getSubject();
    }

    public String extraerRol(String token) {
        return obtenerClaims(token).get("rol", String.class);
    }

    public Long extraerUserId(String token) {
        Number id = obtenerClaims(token).get("userId", Number.class);
        return id != null ? id.longValue() : null;
    }

    @Override
    public boolean validarToken(String token, Usuario usuario) {
        try {
            Claims claims = obtenerClaims(token);
            String username = claims.getSubject();
            Date expiration = claims.getExpiration();
            return username.equals(usuario.getUsername()) && expiration.after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    public boolean validarTokenSimple(String token) {
        try {
            Claims claims = obtenerClaims(token);
            return claims.getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    private Claims obtenerClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
