package com.upc.trashtracker.dto.respuesta;

import com.upc.trashtracker.entidades.AsistenciaEvento;

/** Datos de AsistenciaEvento que se devuelven al cliente (sin relaciones JPA). */
public record AsistenciaEventoRespuesta(Long idAsistenciaEvento, Boolean confirmado, Long eventoId, Long usuarioId) {
    public static AsistenciaEventoRespuesta de(AsistenciaEvento a) {
        return new AsistenciaEventoRespuesta(a.getIdAsistenciaEvento(), a.getConfirmado(), a.getEvento() != null ? a.getEvento().getIdEvento() : null, Ref.id(a.getUsuario()));
    }
}
