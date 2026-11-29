package com.upc.trashtracker.dto.respuesta;

import com.upc.trashtracker.entidades.Rol;

/** Datos de Rol que se devuelven al cliente (sin relaciones JPA). */
public record RolRespuesta(Long idRol, String nombreRol, String descripcion) {
    public static RolRespuesta de(Rol r) {
        return new RolRespuesta(r.getIdRol(), r.getNombreRol(), r.getDescripcion());
    }
}
