package com.autofixpro.infraestructura.adaptador.entrada.rest;

import com.autofixpro.dominio.modelo.Vehiculo;
import com.autofixpro.dominio.puerto.entrada.VehiculoUseCase;
import com.autofixpro.infraestructura.adaptador.entrada.rest.dto.ActualizarKilometrajeDTO;
import com.autofixpro.infraestructura.adaptador.entrada.rest.dto.ActualizarVehiculoDTO;
import com.autofixpro.infraestructura.adaptador.entrada.rest.dto.CrearVehiculoDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/vehiculos")
@Tag(name = "AutoFix - 2. Vehículos", description = "Endpoints para registro vehicular, kilometraje y búsqueda")
public class VehiculoController {

    private final VehiculoUseCase vehiculoUseCase;

    public VehiculoController(VehiculoUseCase vehiculoUseCase) {
        this.vehiculoUseCase = vehiculoUseCase;
    }

    @PostMapping
    @Operation(summary = "Registrar nuevo vehículo asociado a un cliente")
    public ResponseEntity<Vehiculo> registrar(@Valid @RequestBody CrearVehiculoDTO dto) {
        Vehiculo vehiculo = vehiculoUseCase.registrarCompleto(
                dto.placa(),
                dto.marca(),
                dto.modelo(),
                dto.anio(),
                dto.color(),
                dto.kilometraje(),
                dto.numeroVin(),
                dto.clienteId(), dto.combustible()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculo);
    }

    @PatchMapping("/{id}/kilometraje")
    @Operation(summary = "Actualizar el odómetro / kilometraje del vehículo")
    public ResponseEntity<Vehiculo> actualizarKilometraje(@PathVariable Long id, @Valid @RequestBody ActualizarKilometrajeDTO dto) {
        return ResponseEntity.ok(vehiculoUseCase.actualizarKilometraje(id, dto.nuevoKilometraje()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar datos completos del vehículo (Solo Administrador / Jefe de Taller)")
    public ResponseEntity<Vehiculo> actualizar(@PathVariable Long id, @Valid @RequestBody ActualizarVehiculoDTO dto) {
        Vehiculo vehiculo = vehiculoUseCase.actualizarCompleto(
                id, dto.marca(), dto.modelo(), dto.anio(), dto.color(), dto.kilometraje(), dto.numeroVin(), dto.combustible()
        );
        return ResponseEntity.ok(vehiculo);
    }

    @GetMapping
    @Operation(summary = "Listar todos los vehículos registrados")
    public ResponseEntity<List<Vehiculo>> listar() {
        return ResponseEntity.ok(vehiculoUseCase.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener vehículo por ID")
    public ResponseEntity<Vehiculo> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(vehiculoUseCase.obtenerPorId(id));
    }

    @GetMapping("/placa/{placa}")
    @Operation(summary = "Buscar vehículo por placa")
    public ResponseEntity<Vehiculo> buscarPorPlaca(@PathVariable String placa) {
        return ResponseEntity.ok(vehiculoUseCase.buscarPorPlaca(placa));
    }

    @GetMapping("/cliente/{clienteId}")
    @Operation(summary = "Listar vehículos de un cliente")
    public ResponseEntity<List<Vehiculo>> listarPorCliente(@PathVariable Long clienteId) {
        return ResponseEntity.ok(vehiculoUseCase.listarPorCliente(clienteId));
    }
}
