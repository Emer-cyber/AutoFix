package com.autofixpro.dominio.modelo;
import java.util.List;

public record SeguimientoCliente(Vehiculo vehiculo, String propietario, String telefono,
        List<OrdenTrabajo> ordenes, List<CitaTaller> citas) {}
