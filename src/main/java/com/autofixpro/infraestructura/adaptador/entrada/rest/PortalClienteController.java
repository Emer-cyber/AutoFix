package com.autofixpro.infraestructura.adaptador.entrada.rest;

import com.autofixpro.dominio.modelo.SeguimientoCliente;
import com.autofixpro.dominio.puerto.entrada.PortalClienteUseCase;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/portal")
@Tag(name = "Portal del cliente", description = "Consulta con placa y documento del titular")
public class PortalClienteController {
    private final PortalClienteUseCase portal;
    public PortalClienteController(PortalClienteUseCase portal) { this.portal = portal; }
    public record Consulta(@NotBlank String placa, @NotBlank String documento) {}
    @PostMapping("/seguimiento")
    public SeguimientoCliente consultar(@Valid @RequestBody Consulta consulta) {
        return portal.consultar(consulta.placa(), consulta.documento());
    }
    @GetMapping("/disponibilidad/{placa}")
    public PortalClienteUseCase.Disponibilidad disponibilidad(@PathVariable String placa) {
        return portal.disponibilidad(placa);
    }
    @PostMapping("/citas/{id}/leida")
    public ResponseEntity<Void> leida(@PathVariable Long id, @Valid @RequestBody Consulta consulta) {
        portal.marcarLeida(id, consulta.placa(), consulta.documento());
        return ResponseEntity.noContent().build();
    }
}
