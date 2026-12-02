'use strict';

// Presentación compartida por el portal, el taller y la orden imprimible.
function etiqueta(value) {
    const labels = {
        RECEPCION:'Recepción', DIAGNOSTICO:'Diagnóstico', EN_REPARACION:'En reparación',
        PRUEBA_RUTA:'Control de calidad', FINALIZADO:'Listo para entrega', ENTREGADO:'Entregado', CANCELADO:'Cancelado',
        PENDIENTE:'Pendiente', CONFIRMADA:'Confirmada', RECHAZADA:'Rechazada', ATENDIDA:'Atendida',
        LUBRICANTES_FLUIDOS:'Lubricantes y fluidos', ELECTRICO_ILUMINACION:'Eléctrico e iluminación',
        FRENOS_SUSPENSION:'Frenos y suspensión', MOTOR_GASOLINA:'Motor a gasolina', MOTOR_DIESEL:'Motor diésel',
        SISTEMA_ELECTRICO:'Sistema eléctrico', MECANICA_GENERAL:'Mecánica general', TRANSMISION:'Transmisión',
        CONSUMO_OT:'Consumo en orden', INICIAL:'Stock inicial', APERTURA:'Saldo de apertura'
    };
    return labels[value] || String(value || '').toLowerCase().replaceAll('_', ' ').replace(/^./, c => c.toUpperCase());
}

function nombreTecnico(value, pendiente = 'Sin técnico asignado') {
    if (!value) return pendiente;
    return String(value).replace(/\(([A-Z_]+)\)/g, (coincidencia, especialidad) => `(${etiqueta(especialidad)})`);
}
