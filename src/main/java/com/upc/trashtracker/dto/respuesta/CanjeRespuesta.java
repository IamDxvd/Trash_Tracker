package com.upc.trashtracker.dto.respuesta;

import com.upc.trashtracker.entidades.Canje;

/** Datos de Canje que se devuelven al cliente (sin relaciones JPA). */
public record CanjeRespuesta(Long idCanje, java.time.LocalDateTime fecha, String estado, Long usuarioId, Long recompensaId, String recompensaNombre) {
    public static CanjeRespuesta de(Canje c) {
        return new CanjeRespuesta(c.getIdCanje(), c.getFecha(), c.getEstado(), Ref.id(c.getUsuario()), c.getRecompensa() != null ? c.getRecompensa().getIdRecompensa() : null, c.getRecompensa() != null ? c.getRecompensa().getNombre() : null);
    }
}
