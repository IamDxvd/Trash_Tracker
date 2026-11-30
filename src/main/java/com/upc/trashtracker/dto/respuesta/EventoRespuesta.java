package com.upc.trashtracker.dto.respuesta;

import com.upc.trashtracker.entidades.Evento;

/** Datos de Evento que se devuelven al cliente (sin relaciones JPA). */
public record EventoRespuesta(Long idEvento, java.time.LocalDate fecha, java.time.LocalTime hora, String ubicacion, Long grupoId, String grupoNombre, Long organizadorId, String organizadorNombre, long totalConfirmados) {
    public static EventoRespuesta de(Evento e) {
        return new EventoRespuesta(e.getIdEvento(), e.getFecha(), e.getHora(), e.getUbicacion(), e.getGrupo() != null ? e.getGrupo().getIdGrupo() : null, e.getGrupo() != null ? e.getGrupo().getNombre() : null, Ref.id(e.getOrganizador()), e.getOrganizador() != null ? e.getOrganizador().getNombre() : null,
                e.getAsistencias() == null ? 0 : e.getAsistencias().stream().filter(a -> Boolean.TRUE.equals(a.getConfirmado())).count());
    }
}
