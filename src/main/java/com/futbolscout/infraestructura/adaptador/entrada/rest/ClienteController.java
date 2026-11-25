package com.futbolscout.infraestructura.adaptador.entrada.rest;

import com.futbolscout.dominio.modelo.Cliente;
import com.futbolscout.dominio.puerto.entrada.ClienteUseCase;
import com.futbolscout.infraestructura.adaptador.entrada.rest.dto.ActualizarClienteDTO;
import com.futbolscout.infraestructura.adaptador.entrada.rest.dto.CrearClienteDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/clientes")
@Tag(name = "AutoFix - 1. Clientes", description = "Endpoints para registro y consulta de propietarios de vehículos")
public class ClienteController {

    private final ClienteUseCase clienteUseCase;

    public ClienteController(ClienteUseCase clienteUseCase) {
        this.clienteUseCase = clienteUseCase;
    }

    @PostMapping
    @Operation(summary = "Registrar nuevo cliente en taller")
    public ResponseEntity<Cliente> registrar(@Valid @RequestBody CrearClienteDTO dto) {
        Cliente cliente = clienteUseCase.registrarCliente(
                dto.dniRuc(),
                dto.nombre(),
                dto.apellido(),
                dto.telefono(),
                dto.email(),
                dto.direccion()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(cliente);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar datos de un cliente existente")
    public ResponseEntity<Cliente> actualizar(@PathVariable Long id, @Valid @RequestBody ActualizarClienteDTO dto) {
        Cliente actualizado = clienteUseCase.actualizarCliente(
                id,
                dto.dniRuc(),
                dto.nombre(),
                dto.apellido(),
                dto.telefono(),
                dto.email(),
                dto.direccion()
        );
        return ResponseEntity.ok(actualizado);
    }

    @GetMapping
    @Operation(summary = "Listar todos los clientes registrados")
    public ResponseEntity<List<Cliente>> listar() {
        return ResponseEntity.ok(clienteUseCase.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener cliente por ID")
    public ResponseEntity<Cliente> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(clienteUseCase.obtenerPorId(id));
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar cliente por DNI o RUC")
    public ResponseEntity<Cliente> buscarPorDniRuc(@RequestParam String dniRuc) {
        return ResponseEntity.ok(clienteUseCase.obtenerPorDniRuc(dniRuc));
    }
}
