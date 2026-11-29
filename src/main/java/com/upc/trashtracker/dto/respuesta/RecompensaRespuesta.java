package com.upc.trashtracker.dto.respuesta;

import com.upc.trashtracker.entidades.Recompensa;

/** Datos de Recompensa que se devuelven al cliente (sin relaciones JPA). */
public record RecompensaRespuesta(Long idRecompensa, String nombre, Integer costoPuntos, Integer stock) {
    public static RecompensaRespuesta de(Recompensa r) {
        return new RecompensaRespuesta(r.getIdRecompensa(), r.getNombre(), r.getCostoPuntos(), r.getStock());
    }
}
