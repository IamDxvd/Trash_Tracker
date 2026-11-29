package com.upc.trashtracker.dto.respuesta;

import com.upc.trashtracker.entidades.HistorialPuntos;

/** Datos de HistorialPuntos que se devuelven al cliente (sin relaciones JPA). */
public record HistorialPuntosRespuesta(Long idHistorialPuntos, Integer cantidad, String motivo, java.time.LocalDateTime fecha, Long usuarioId) {
    public static HistorialPuntosRespuesta de(HistorialPuntos h) {
        return new HistorialPuntosRespuesta(h.getIdHistorialPuntos(), h.getCantidad(), h.getMotivo(), h.getFecha(), Ref.id(h.getUsuario()));
    }
}
