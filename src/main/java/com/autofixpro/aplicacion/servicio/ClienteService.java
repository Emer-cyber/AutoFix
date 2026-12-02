package com.autofixpro.aplicacion.servicio;

import com.autofixpro.dominio.excepcion.RecursoNoEncontradoExcepcion;
import com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion;
import com.autofixpro.dominio.modelo.Cliente;
import com.autofixpro.dominio.puerto.entrada.ClienteUseCase;
import com.autofixpro.dominio.puerto.salida.ClienteRepositoryPort;

import java.util.List;

/**
 * Servicio de aplicación para la gestión de clientes automotrices.
 */
public class ClienteService implements ClienteUseCase {

    private final ClienteRepositoryPort clienteRepository;

    public ClienteService(ClienteRepositoryPort clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    public Cliente registrarCliente(String dniRuc, String nombre, String apellido, String telefono, String email, String direccion) {
        if (dniRuc == null || dniRuc.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("El DNI o RUC del cliente es obligatorio");
        }
        String docLimpio = dniRuc.trim();
        validarDocumento(docLimpio);
        if (clienteRepository.existePorDniRuc(docLimpio)) {
            throw new ReglaNegocioExcepcion("Ya existe un cliente registrado con el DNI/RUC: " + docLimpio);
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ReglaNegocioExcepcion("El nombre del cliente es obligatorio");
        }

        validarContacto(telefono, email);
        Cliente cliente = new Cliente(null, docLimpio, nombre.trim(), apellido != null ? apellido.trim() : "", telefono, email, direccion);
        return clienteRepository.guardar(cliente);
    }

    @Override
    public Cliente actualizarCliente(Long id, String dniRuc, String nombre, String apellido, String telefono, String email, String direccion) {
        Cliente existente = obtenerPorId(id);
        validarContacto(telefono, email);

        if (dniRuc != null && !dniRuc.trim().isEmpty()) {
            String docLimpio = dniRuc.trim();
            validarDocumento(docLimpio);
            if (!docLimpio.equalsIgnoreCase(existente.getDniRuc()) && clienteRepository.existePorDniRuc(docLimpio)) {
                throw new ReglaNegocioExcepcion("Ya existe otro cliente con el DNI/RUC: " + docLimpio);
            }
            existente.setDniRuc(docLimpio);
        }

        if (nombre != null && !nombre.trim().isEmpty()) {
            existente.setNombre(nombre.trim());
        }
        if (apellido != null) {
            existente.setApellido(apellido.trim());
        }
        if (telefono != null) {
            existente.setTelefono(telefono.trim());
        }
        if (email != null) {
            existente.setEmail(email.trim());
        }
        if (direccion != null) {
            existente.setDireccion(direccion.trim());
        }

        return clienteRepository.guardar(existente);
    }

    private void validarContacto(String telefono, String email) {
        if (telefono != null && !telefono.isBlank() && !telefono.matches("[+0-9 ()-]{7,20}"))
            throw new ReglaNegocioExcepcion("El teléfono no tiene un formato válido");
        if (email != null && !email.isBlank() && !email.matches("[^ @]+@[^ @]+\\.[^ @]+"))
            throw new ReglaNegocioExcepcion("El correo no tiene un formato válido");
    }
    private void validarDocumento(String documento) {
        if (!documento.matches("\\d{8}|\\d{11}"))
            throw new ReglaNegocioExcepcion("El DNI debe tener 8 dígitos y el RUC 11 dígitos");
    }

    @Override
    public Cliente obtenerPorId(Long id) {
        return clienteRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Cliente no encontrado con ID: " + id));
    }

    @Override
    public Cliente obtenerPorDniRuc(String dniRuc) {
        return clienteRepository.buscarPorDniRuc(dniRuc)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Cliente no encontrado con DNI/RUC: " + dniRuc));
    }

    @Override
    public List<Cliente> listarTodos() {
        return clienteRepository.listarTodos();
    }
}
