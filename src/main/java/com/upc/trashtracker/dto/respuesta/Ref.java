package com.upc.trashtracker.dto.respuesta;

import com.upc.trashtracker.entidades.Usuario;

final class Ref {
    private Ref() {}
    static Long id(Usuario u) { return u != null ? u.getIdUsuario() : null; }
}
