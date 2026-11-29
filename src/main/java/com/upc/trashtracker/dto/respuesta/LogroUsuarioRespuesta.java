package com.upc.trashtracker.dto.respuesta;

import com.upc.trashtracker.entidades.LogroUsuario;

/** Datos de LogroUsuario que se devuelven al cliente (sin relaciones JPA). */
public record LogroUsuarioRespuesta(Long idLogroUsuario, java.time.LocalDate fechaObtenido, Long usuarioId, Long logroId, String logroNombre) {
    public static LogroUsuarioRespuesta de(LogroUsuario l) {
        return new LogroUsuarioRespuesta(l.getIdLogroUsuario(), l.getFechaObtenido(), Ref.id(l.getUsuario()), l.getLogro() != null ? l.getLogro().getIdLogro() : null, l.getLogro() != null ? l.getLogro().getNombre() : null);
    }
}
