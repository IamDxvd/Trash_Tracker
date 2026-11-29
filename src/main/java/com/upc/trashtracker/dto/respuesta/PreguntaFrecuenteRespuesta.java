package com.upc.trashtracker.dto.respuesta;

import com.upc.trashtracker.entidades.PreguntaFrecuente;

/** Datos de PreguntaFrecuente que se devuelven al cliente (sin relaciones JPA). */
public record PreguntaFrecuenteRespuesta(Long idPreguntaFrecuente, String pregunta, String respuesta, String categoria) {
    public static PreguntaFrecuenteRespuesta de(PreguntaFrecuente p) {
        return new PreguntaFrecuenteRespuesta(p.getIdPreguntaFrecuente(), p.getPregunta(), p.getRespuesta(), p.getCategoria());
    }
}
