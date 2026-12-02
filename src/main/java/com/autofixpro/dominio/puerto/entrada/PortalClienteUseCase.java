package com.autofixpro.dominio.puerto.entrada;
import com.autofixpro.dominio.modelo.SeguimientoCliente;

public interface PortalClienteUseCase {
    SeguimientoCliente consultar(String placa, String documento);
    Disponibilidad disponibilidad(String placa);
    void marcarLeida(Long id, String placa, String documento);
    record Disponibilidad(boolean registrado, boolean ordenActiva) {}
}
