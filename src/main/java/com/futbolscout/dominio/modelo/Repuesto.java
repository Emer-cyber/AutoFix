package com.futbolscout.dominio.modelo;

import java.math.BigDecimal;

/**
 * Modelo de dominio puro para Repuestos y Materiales del almacén.
 */
public class Repuesto {
    private Long id;
    private String codigoOEM;
    private String nombre;
    private CategoriaRepuesto categoria;
    private String marca;
    private Integer stock;
    private Integer stockMinimo;
    private BigDecimal precioVenta;
    private BigDecimal costoCompra;
    private String ubicacionAlmacen;

    public Repuesto() {
        this.stock = 0;
        this.stockMinimo = 5;
        this.precioVenta = BigDecimal.ZERO;
        this.costoCompra = BigDecimal.ZERO;
    }

    public Repuesto(Long id, String codigoOEM, String nombre, CategoriaRepuesto categoria, String marca, Integer stock, Integer stockMinimo, BigDecimal precioVenta, BigDecimal costoCompra, String ubicacionAlmacen) {
        this.id = id;
        this.codigoOEM = codigoOEM;
        this.nombre = nombre;
        this.categoria = categoria;
        this.marca = marca;
        this.stock = stock != null ? stock : 0;
        this.stockMinimo = stockMinimo != null ? stockMinimo : 5;
        this.precioVenta = precioVenta != null ? precioVenta : BigDecimal.ZERO;
        this.costoCompra = costoCompra != null ? costoCompra : BigDecimal.ZERO;
        this.ubicacionAlmacen = ubicacionAlmacen;
    }

    public boolean isBajoStock() {
        return stock != null && stockMinimo != null && stock <= stockMinimo;
    }

    public void descontarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a descontar debe ser mayor a cero");
        }
        if (this.stock < cantidad) {
            throw new IllegalStateException("Stock insuficiente del repuesto '" + nombre + "'. Disponible: " + this.stock + ", Solicitado: " + cantidad);
        }
        this.stock -= cantidad;
    }

    public void aumentarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a ingresar debe ser mayor a cero");
        }
        this.stock += cantidad;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigoOEM() {
        return codigoOEM;
    }

    public void setCodigoOEM(String codigoOEM) {
        this.codigoOEM = codigoOEM;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public CategoriaRepuesto getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaRepuesto categoria) {
        this.categoria = categoria;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Integer getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(Integer stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public BigDecimal getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(BigDecimal precioVenta) {
        this.precioVenta = precioVenta;
    }

    public BigDecimal getCostoCompra() {
        return costoCompra;
    }

    public void setCostoCompra(BigDecimal costoCompra) {
        this.costoCompra = costoCompra;
    }

    public String getUbicacionAlmacen() {
        return ubicacionAlmacen;
    }

    public void setUbicacionAlmacen(String ubicacionAlmacen) {
        this.ubicacionAlmacen = ubicacionAlmacen;
    }
}
