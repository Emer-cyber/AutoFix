package com.futbolscout.infraestructura.adaptador.salida.persistencia.adaptador;

import com.futbolscout.dominio.modelo.CategoriaRepuesto;
import com.futbolscout.dominio.modelo.Repuesto;
import com.futbolscout.dominio.puerto.salida.RepuestoRepositoryPort;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.entidad.RepuestoEntity;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.mapeador.RepuestoMapper;
import com.futbolscout.infraestructura.adaptador.salida.persistencia.repositorio.RepuestoSpringDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class RepuestoPersistenceAdapter implements RepuestoRepositoryPort {

    private final RepuestoSpringDataRepository repository;

    public RepuestoPersistenceAdapter(RepuestoSpringDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public Repuesto guardar(Repuesto repuesto) {
        RepuestoEntity entity = RepuestoMapper.aEntidad(repuesto);
        RepuestoEntity guardado = repository.save(entity);
        return RepuestoMapper.aDominio(guardado);
    }

    @Override
    public Optional<Repuesto> buscarPorId(Long id) {
        return repository.findById(id).map(RepuestoMapper::aDominio);
    }

    @Override
    public Optional<Repuesto> buscarPorCodigoOEM(String codigoOEM) {
        return repository.findByCodigoOEMIgnoreCase(codigoOEM).map(RepuestoMapper::aDominio);
    }

    @Override
    public List<Repuesto> listarTodos() {
        return repository.findAll().stream()
                .map(RepuestoMapper::aDominio)
                .toList();
    }

    @Override
    public List<Repuesto> listarPorCategoria(CategoriaRepuesto categoria) {
        return repository.findByCategoria(categoria).stream()
                .map(RepuestoMapper::aDominio)
                .toList();
    }

    @Override
    public List<Repuesto> listarBajoStock() {
        return repository.findBajoStock().stream()
                .map(RepuestoMapper::aDominio)
                .toList();
    }

    @Override
    public List<Repuesto> buscarPorNombre(String termino) {
        return repository.findByNombreContainingIgnoreCase(termino).stream()
                .map(RepuestoMapper::aDominio)
                .toList();
    }

    @Override
    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}
