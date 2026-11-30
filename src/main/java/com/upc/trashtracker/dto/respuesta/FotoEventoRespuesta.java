package com.upc.trashtracker.dto.respuesta;

import com.upc.trashtracker.entidades.FotoEvento;

/** Datos de FotoEvento que se devuelven al cliente (sin relaciones JPA). */
public record FotoEventoRespuesta(Long idFotoEvento, String urlFoto, Long eventoId, Long usuarioId) {
    public static FotoEventoRespuesta de(FotoEvento f) {
        return new FotoEventoRespuesta(f.getIdFotoEvento(), f.getUrlFoto(), f.getEvento() != null ? f.getEvento().getIdEvento() : null, Ref.id(f.getUsuario()));
    }
}
