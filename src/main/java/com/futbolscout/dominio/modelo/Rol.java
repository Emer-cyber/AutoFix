package com.futbolscout.dominio.modelo;

/**
 * Roles del sistema para el control de acceso basado en roles (RBAC) en AutoFix Pro.
 */
public enum Rol {
    ADMIN,
    JEFE_TALLER,
    MECANICO,
    CAJERO,
    CLIENTE,
    // Compatibilidad
    ORGANIZADOR,
    ARBITRO,
    VISOR
}
