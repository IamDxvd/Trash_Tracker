package com.upc.trashtracker.dto.respuesta;

import com.upc.trashtracker.entidades.Usuario;

/** Datos de Usuario que se devuelven al cliente (sin relaciones JPA). */
public record UsuarioRespuesta(Long idUsuario, String nombre, String correo, String idiomaPreferido, Integer nivel, Integer puntosTotales, String rol, String apodo, String fotoPerfil) {
    public static UsuarioRespuesta de(Usuario u) {
        return new UsuarioRespuesta(u.getIdUsuario(), u.getNombre(), u.getCorreo(), u.getIdiomaPreferido(), u.getNivel(), u.getPuntosTotales(), u.getRol() != null ? u.getRol().getNombreRol() : null, u.getApodo(), u.getFotoPerfil());
    }
}
