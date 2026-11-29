package com.upc.trashtracker.dto.respuesta;

import com.upc.trashtracker.entidades.TipoResiduo;

/** Datos de TipoResiduo que se devuelven al cliente (sin relaciones JPA). */
public record TipoResiduoRespuesta(Long idTipoResiduo, String nombre) {
    public static TipoResiduoRespuesta de(TipoResiduo t) {
        return new TipoResiduoRespuesta(t.getIdTipoResiduo(), t.getNombre());
    }
}
