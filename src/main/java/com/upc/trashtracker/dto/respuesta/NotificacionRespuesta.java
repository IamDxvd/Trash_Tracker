package com.upc.trashtracker.dto.respuesta;

import com.upc.trashtracker.entidades.Notificacion;

/** Datos de Notificacion que se devuelven al cliente (sin relaciones JPA). */
public record NotificacionRespuesta(Long idNotificacion, String tipo, String contenido, Boolean leido, java.time.LocalDateTime fecha, Long usuarioId, Long eventoId) {
    public static NotificacionRespuesta de(Notificacion n) {
        return new NotificacionRespuesta(n.getIdNotificacion(), n.getTipo(), n.getContenido(), n.getLeido(), n.getFecha(), Ref.id(n.getUsuario()), n.getEventoId());
    }
}
