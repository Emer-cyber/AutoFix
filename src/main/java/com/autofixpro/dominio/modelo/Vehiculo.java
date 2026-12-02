package com.autofixpro.dominio.modelo;

/**
 * Modelo de dominio puro para Vehículos automotores que ingresan al taller.
 */
public class Vehiculo {
    private Long id;
    private String placa;
    private String marca;
    private String modelo;
    private Integer anio;
    private String color;
    private Integer kilometraje;
    private String numeroVin;
    private Long clienteId;
    private String combustible;

    public Vehiculo() {
    }

    public Vehiculo(Long id, String placa, String marca, String modelo, Integer anio, String color, Integer kilometraje, String numeroVin, Long clienteId) {
        this.id = id;
        this.placa = (placa != null) ? placa.toUpperCase().trim() : null;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.color = color;
        this.kilometraje = kilometraje;
        this.numeroVin = numeroVin;
        this.clienteId = clienteId;
    }

    public String getDescripcionCorta() {
        return marca + " " + modelo + " (" + anio + ") - " + placa;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = (placa != null) ? placa.toUpperCase().trim() : null;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public Integer getAnio() {
        return anio;
    }

    public void setAnio(Integer anio) {
        this.anio = anio;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Integer getKilometraje() {
        return kilometraje;
    }

    public void setKilometraje(Integer kilometraje) {
        if (kilometraje == null || kilometraje < 0 || this.kilometraje != null && kilometraje < this.kilometraje)
            throw new com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion("El kilometraje no puede disminuir ni ser negativo");
        this.kilometraje = kilometraje;
    }

    public String getNumeroVin() {
        return numeroVin;
    }

    public void setNumeroVin(String numeroVin) {
        this.numeroVin = numeroVin;
    }

    public String getCombustible() { return combustible; }
    public void setCombustible(String combustible) {
        if (combustible != null && !combustible.isBlank()) {
            String valor = combustible.trim();
            if (!java.util.Set.of("Gasolina", "Diesel", "Diésel", "GLP", "GNV", "Híbrido", "Eléctrico").contains(valor))
                throw new com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion("Tipo de combustible no válido");
            this.combustible = valor;
        }
    }
    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }
}
