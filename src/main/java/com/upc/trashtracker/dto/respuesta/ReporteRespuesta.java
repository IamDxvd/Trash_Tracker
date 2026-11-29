package com.upc.trashtracker.dto.respuesta;

import com.upc.trashtracker.entidades.Reporte;

/** Datos de Reporte que se devuelven al cliente (sin relaciones JPA). */
public record ReporteRespuesta(Long idReporte, String descripcion, String fotoUrl, java.math.BigDecimal latitud, java.math.BigDecimal longitud, String estado, java.time.LocalDateTime fechaHora, Long usuarioId, String usuarioNombre, Long tipoResiduoId, String tipoResiduoNombre) {
    public static ReporteRespuesta de(Reporte r) {
        return new ReporteRespuesta(r.getIdReporte(), r.getDescripcion(), r.getFotoUrl(), r.getLatitud(), r.getLongitud(), r.getEstado(), r.getFechaHora(), Ref.id(r.getUsuario()), r.getUsuario() != null ? r.getUsuario().getNombre() : null, r.getTipoResiduo() != null ? r.getTipoResiduo().getIdTipoResiduo() : null, r.getTipoResiduo() != null ? r.getTipoResiduo().getNombre() : null);
    }
}
