package com.autofixpro.infraestructura.adaptador.salida.persistencia.mapeador;

import com.autofixpro.dominio.modelo.CitaTaller;
import com.autofixpro.infraestructura.adaptador.salida.persistencia.entidad.CitaTallerEntity;

public class CitaTallerMapper {

    public static CitaTaller aDominio(CitaTallerEntity entity) {
        if (entity == null) return null;
        CitaTaller cita = new CitaTaller(
                entity.getId(),
                entity.getCodigoTicket(),
                entity.getPlaca(),
                entity.getVehiculoId(),
                entity.getVehiculoDescripcion(),
                entity.getClienteId(),
                entity.getNombreCliente(),
                entity.getTelefonoContacto(),
                entity.getMotivoFalla(),
                entity.getFechaSolicitud(),
                entity.getFechaDeseada(),
                entity.getTurnoDeseado(),
                entity.getEstado(),
                entity.getFechaConfirmada(),
                entity.getHoraConfirmada(),
                entity.getMensajeRespuesta(),
                entity.isLeidaPorCliente()
        );
        cita.setOrdenTrabajoId(entity.getOrdenTrabajoId());
        return cita;
    }

    public static CitaTallerEntity aEntidad(CitaTaller dominio) {
        if (dominio == null) return null;
        return new CitaTallerEntity(
                dominio.getId(),
                dominio.getCodigoTicket(),
                dominio.getPlaca(),
                dominio.getVehiculoId(),
                dominio.getVehiculoDescripcion(),
                dominio.getClienteId(),
                dominio.getNombreCliente(),
                dominio.getTelefonoContacto(),
                dominio.getMotivoFalla(),
                dominio.getFechaSolicitud(),
                dominio.getFechaDeseada(),
                dominio.getTurnoDeseado(),
                dominio.getEstado(),
                dominio.getFechaConfirmada(),
                dominio.getHoraConfirmada(),
                dominio.getMensajeRespuesta(),
                dominio.isLeidaPorCliente(),
                dominio.getOrdenTrabajoId()
        );
    }
}
