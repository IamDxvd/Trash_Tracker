package com.upc.trashtracker.controladores;

import com.upc.trashtracker.dto.*;
import com.upc.trashtracker.dto.respuesta.*;
import com.upc.trashtracker.entidades.*;
import com.upc.trashtracker.repositorio.*;
import com.upc.trashtracker.security.services.AccesoIntegracion;
import com.upc.trashtracker.servicios.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.upc.trashtracker.controladores.Rutas.*;

@RestController
@RequestMapping("/api/evento")
@PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
@RequiredArgsConstructor
public class EventoController {
    private final EventoService servicio;
    private final GrupoRepository grupos;
    private final GrupoComunidadService comunidad;
    private final AccesoIntegracion acceso;

    /** Solo un organizador del grupo (o un administrador) puede crear eventos. */
    @PostMapping({INSERTAR, REGISTRAR})
    public ResponseEntity<EventoRespuesta> guardar(@RequestBody EventoDTO dto) {
        dto.setOrganizadorId(acceso.usuarioDestino(dto.getOrganizadorId()));
        if (!acceso.esAdmin()) exigirOrganizadorDeGrupo(dto.getGrupoId());
        return new ResponseEntity<>(EventoRespuesta.de(servicio.guardar(dto)), HttpStatus.CREATED);
    }

    @GetMapping({LISTAR, LISTADO})
    public List<EventoRespuesta> listar() {
        return mapear(servicio.listarTodos(), EventoRespuesta::de);
    }

    @GetMapping({BUSCAR, BUSCAR_ANTIGUO})
    public EventoRespuesta buscarPorId(@PathVariable Long id) {
        return EventoRespuesta.de(o404(servicio.buscarPorId(id), "Evento", id));
    }

    @PutMapping({ACTUALIZAR, MODIFICAR})
    public EventoRespuesta actualizar(@PathVariable Long id, @RequestBody EventoDTO dto) {
        Evento e = o404(servicio.buscarPorId(id), "Evento", id);
        if (!acceso.esAdmin()) {
            exigirPuedeGestionar(e);
            dto.setOrganizadorId(null);
            if (dto.getGrupoId() != null) exigirOrganizadorDeGrupo(dto.getGrupoId());
        }
        return EventoRespuesta.de(servicio.actualizar(id, dto));
    }

    @DeleteMapping({ELIMINAR, BORRAR})
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Evento e = o404(servicio.buscarPorId(id), "Evento", id);
        if (!acceso.esAdmin()) exigirPuedeGestionar(e);
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private void exigirPuedeGestionar(Evento e) {
        Long yo = acceso.usuarioActualId();
        boolean esOrganizadorDelEvento = e.getOrganizador() != null && yo.equals(e.getOrganizador().getIdUsuario());
        boolean administraGrupo = e.getGrupo() != null && comunidad.puedeAdministrar(e.getGrupo(), yo);
        if (!esOrganizadorDelEvento && !administraGrupo) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo el organizador del evento o del grupo puede modificarlo");
        }
    }

    private void exigirOrganizadorDeGrupo(Long idGrupo) {
        if (idGrupo == null) throw new IllegalArgumentException("Debes indicar el grupo del evento");
        Grupo g = o404(grupos.findById(idGrupo), "Grupo", idGrupo);
        if (!comunidad.puedeAdministrar(g, acceso.usuarioActualId())) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo un organizador del grupo puede crear o mover eventos");
        }
    }
}
