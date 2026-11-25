package com.futbolscout.infraestructura.adaptador.entrada.rest.dto;

import com.futbolscout.dominio.modelo.CategoriaRepuesto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record CrearRepuestoDTO(
        String codigoOEM,

        @NotBlank(message = "El nombre del repuesto es obligatorio")
        String nombre,

        @NotNull(message = "La categoría es obligatoria")
        CategoriaRepuesto categoria,

        String marca,

        @PositiveOrZero(message = "El stock inicial no puede ser negativo")
        Integer stockInicial,

        @PositiveOrZero(message = "El stock mínimo no puede ser negativo")
        Integer stockMinimo,

        @NotNull(message = "El precio de venta es obligatorio")
        @PositiveOrZero(message = "El precio de venta no puede ser negativo")
        BigDecimal precioVenta,

        @PositiveOrZero(message = "El costo de compra no puede ser negativo")
        BigDecimal costoCompra,

        String ubicacion
) {}
