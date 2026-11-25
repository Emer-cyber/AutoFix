package com.futbolscout.dominio.modelo;

/**
 * Especialidades técnicas de los mecánicos en el taller.
 */
public enum EspecialidadMecanico {
    MOTOR_GASOLINA("Motor a Gasolina / Inyección"),
    MOTOR_DIESEL("Sistemas Diésel / Common Rail"),
    FRENOS_SUSPENSION("Frenos, Dirección y Suspensión"),
    SISTEMA_ELECTRICO("Electricidad y Escaneo Electrónico"),
    TRANSMISION("Cajas Mecánicas y Automáticas"),
    MECANICA_GENERAL("Mecánica General y Mantenimiento Periódico");

    private final String etiqueta;

    EspecialidadMecanico(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
