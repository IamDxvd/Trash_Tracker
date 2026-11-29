package com.upc.trashtracker.dto.respuesta;

import com.upc.trashtracker.entidades.CuentaVinculada;

/** Datos de CuentaVinculada que se devuelven al cliente (sin relaciones JPA). */
public record CuentaVinculadaRespuesta(Long idCuentaVinculada, String proveedor, String idExterno, Long usuarioId) {
    public static CuentaVinculadaRespuesta de(CuentaVinculada c) {
        return new CuentaVinculadaRespuesta(c.getIdCuentaVinculada(), c.getProveedor(), c.getIdExterno(), Ref.id(c.getUsuario()));
    }
}
