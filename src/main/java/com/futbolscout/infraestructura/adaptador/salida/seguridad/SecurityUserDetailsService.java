package com.futbolscout.infraestructura.adaptador.salida.seguridad;

import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.UsuarioEntity;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio.UsuarioSpringDataRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class SecurityUserDetailsService implements UserDetailsService {

    private final UsuarioSpringDataRepository usuarioRepository;

    public SecurityUserDetailsService(UsuarioSpringDataRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UsuarioEntity entity = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        return new User(
                entity.getUsername(),
                entity.getPasswordHash(),
                entity.isActivo(),
                true,
                true,
                true,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + entity.getRol().name()))
        );
    }
}
