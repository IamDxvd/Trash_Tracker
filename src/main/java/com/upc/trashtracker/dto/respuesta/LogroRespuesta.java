package com.upc.trashtracker.dto.respuesta;

import com.upc.trashtracker.entidades.Logro;

/** Datos de Logro que se devuelven al cliente (sin relaciones JPA). */
public record LogroRespuesta(Long idLogro, String nombre, String criterio, com.upc.trashtracker.entidades.TipoCriterioLogro tipoCriterio, Integer cantidadObjetivo) {
    public static LogroRespuesta de(Logro l) {
        return new LogroRespuesta(l.getIdLogro(), l.getNombre(), l.getCriterio(), l.getTipoCriterio(), l.getCantidadObjetivo());
    }
}
