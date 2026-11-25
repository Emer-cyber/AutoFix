package com.futbolscout.dominio.modelo;

/**
 * Categorías de repuestos y consumibles del almacén del taller.
 */
public enum CategoriaRepuesto {
    LUBRICANTES_FLUIDOS("Aceites, Refrigerantes y Líquidos"),
    FILTROS("Filtros de Aceite, Aire y Combustible"),
    FRENOS("Pastillas, Discos y Zapatas"),
    MOTOR("Bujías, Fajas, Empaquetaduras y Sensores"),
    SUSPENSION_DIRECCION("Amortiguadores, Trapecios y Terminales"),
    ELECTRICO_ILUMINACION("Baterías, Focos, Fusibles y Alternadores");

    private final String descripcion;

    CategoriaRepuesto(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
