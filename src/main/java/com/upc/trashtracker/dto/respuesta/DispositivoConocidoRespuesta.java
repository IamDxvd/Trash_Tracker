package com.upc.trashtracker.dto.respuesta;

import com.upc.trashtracker.entidades.DispositivoConocido;

/** Datos de DispositivoConocido que se devuelven al cliente (sin relaciones JPA). */
public record DispositivoConocidoRespuesta(Long idDispositivoConocido, String tipoDispositivo, java.time.LocalDate fechaPrimerAcceso, Long usuarioId) {
    public static DispositivoConocidoRespuesta de(DispositivoConocido d) {
        return new DispositivoConocidoRespuesta(d.getIdDispositivoConocido(), d.getTipoDispositivo(), d.getFechaPrimerAcceso(), Ref.id(d.getUsuario()));
    }
}
