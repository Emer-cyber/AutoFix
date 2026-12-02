package com.autofixpro.infraestructura.adaptador.salida.persistencia.adaptador;

import com.autofixpro.dominio.puerto.salida.GeneradorCodigoPort;
import com.autofixpro.infraestructura.adaptador.salida.persistencia.entidad.CodigoGeneradoEntity;
import com.autofixpro.infraestructura.adaptador.salida.persistencia.repositorio.CodigoGeneradoRepository;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class GeneradorCodigoAdapter implements GeneradorCodigoPort {
    private final CodigoGeneradoRepository repository;
    public GeneradorCodigoAdapter(CodigoGeneradoRepository repository) { this.repository = repository; }
    @Override
    public String generar(String prefijo) {
        Long id = repository.saveAndFlush(new CodigoGeneradoEntity(prefijo)).getId();
        return prefijo + "-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyMM")) + "-N" + id;
    }
}
