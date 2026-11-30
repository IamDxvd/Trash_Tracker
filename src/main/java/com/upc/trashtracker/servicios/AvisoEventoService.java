package com.upc.trashtracker.servicios;

import com.upc.trashtracker.dto.NotificacionEventoResponseDTO;
import com.upc.trashtracker.entidades.Notificacion;
import com.upc.trashtracker.repositorio.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;

@Service
@RequiredArgsConstructor
public class AvisoEventoService {
    private static final String TIPO = "EVENTO_NUEVO";
    private final EventoRepository eventos;
    private final MiembroGrupoRepository miembros;
    private final NotificacionRepository notificaciones;

    @Transactional(propagation = Propagation.MANDATORY)
    public NotificacionEventoResponseDTO generar(Long eventoId) {
        var evento = eventos.buscarParaActualizar(eventoId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Evento no encontrado."));
        var grupo = evento.getGrupo();
        if (grupo == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El evento debe pertenecer a un grupo.");
        Long organizador = evento.getOrganizador() == null ? null : evento.getOrganizador().getIdUsuario();
        String contenido = "Nuevo evento #" + eventoId + " en el grupo \"" + grupo.getNombre() + "\": "
                + evento.getUbicacion() + ", el " + evento.getFecha()
                + (evento.getHora() == null ? "" : " a las " + evento.getHora().format(DateTimeFormatter.ofPattern("HH:mm"))) + ".";
        int enviadas = 0;
        var destinatarios = new HashSet<Long>();
        for (var miembro : miembros.findByGrupoIdGrupo(grupo.getIdGrupo())) {
            var usuario = miembro.getUsuario();
            if (usuario == null || usuario.getIdUsuario().equals(organizador) || !destinatarios.add(usuario.getIdUsuario())) continue;
            if (notificaciones.existsByEventoIdAndUsuarioIdUsuarioAndTipo(eventoId, usuario.getIdUsuario(), TIPO)) continue;
            Notificacion aviso = new Notificacion();
            aviso.setUsuario(usuario);
            aviso.setEventoId(eventoId);
            aviso.setTipo(TIPO);
            aviso.setContenido(contenido);
            aviso.setLeido(false);
            aviso.setFecha(LocalDateTime.now());
            notificaciones.save(aviso);
            enviadas++;
        }
        return new NotificacionEventoResponseDTO(eventoId, grupo.getIdGrupo(), enviadas, contenido);
    }
}
