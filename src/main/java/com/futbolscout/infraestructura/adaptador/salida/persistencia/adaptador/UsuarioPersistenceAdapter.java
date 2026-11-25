package com.futbolscout.infraestructura.adaptador.salida.persistencia.adaptador;

import com.futbolscout.dominio.modelo.Usuario;
import com.futbolscout.dominio.puerto.salida.UsuarioRepositoryPort;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.UsuarioEntity;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador.UsuarioMapper;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio.UsuarioSpringDataRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UsuarioPersistenceAdapter implements UsuarioRepositoryPort {

    private final UsuarioSpringDataRepository repository;

    public UsuarioPersistenceAdapter(UsuarioSpringDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public Usuario guardar(Usuario usuario) {
        UsuarioEntity entity = UsuarioMapper.aEntidad(usuario);
        UsuarioEntity guardado = repository.save(entity);
        return UsuarioMapper.aDominio(guardado);
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return repository.findById(id).map(UsuarioMapper::aDominio);
    }

    @Override
    public Optional<Usuario> buscarPorUsername(String username) {
        return repository.findByUsername(username).map(UsuarioMapper::aDominio);
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return repository.findByEmail(email).map(UsuarioMapper::aDominio);
    }

    @Override
    public boolean existePorUsername(String username) {
        return repository.existsByUsername(username);
    }

    @Override
    public boolean existePorEmail(String email) {
        return repository.existsByEmail(email);
    }
}
