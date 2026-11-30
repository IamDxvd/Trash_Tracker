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
@RequestMapping("/api/notificacion")
@PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
@RequiredArgsConstructor
public class NotificacionController {
    private final NotificacionService servicio;
    private final NotificacionRepository repositorio;
    private final AccesoIntegracion acceso;

    /** Las notificaciones las genera el sistema; crearlas a mano es solo para administradores. */
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PostMapping({INSERTAR, REGISTRAR})
    public ResponseEntity<NotificacionRespuesta> guardar(@RequestBody NotificacionDTO dto) {
        return new ResponseEntity<>(NotificacionRespuesta.de(servicio.guardar(dto)), HttpStatus.CREATED);
    }

    @GetMapping({LISTAR, LISTADO})
    public List<NotificacionRespuesta> listar() {
        List<Notificacion> lista = acceso.esAdmin() ? servicio.listarTodos()
                : repositorio.findByUsuarioIdUsuarioOrderByFechaDesc(acceso.usuarioActualId());
        return mapear(lista, NotificacionRespuesta::de);
    }

    @GetMapping({BUSCAR, BUSCAR_ANTIGUO})
    public NotificacionRespuesta buscarPorId(@PathVariable Long id) {
        return NotificacionRespuesta.de(obtenerPropia(id));
    }

    /** El ciudadano solo puede marcar como leida su propia notificacion. */
    @PutMapping({ACTUALIZAR, MODIFICAR})
    public NotificacionRespuesta actualizar(@PathVariable Long id, @RequestBody NotificacionDTO dto) {
        Notificacion actual = obtenerPropia(id);
        if (!acceso.esAdmin()) {
            NotificacionDTO soloLectura = new NotificacionDTO();
            soloLectura.setTipo(actual.getTipo());
            soloLectura.setContenido(actual.getContenido());
            soloLectura.setLeido(dto.getLeido());
            dto = soloLectura;
        }
        return NotificacionRespuesta.de(servicio.actualizar(id, dto));
    }

    @DeleteMapping({ELIMINAR, BORRAR})
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        obtenerPropia(id);
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private Notificacion obtenerPropia(Long id) {
        Notificacion n = o404(servicio.buscarPorId(id), "Notificacion", id);
        acceso.exigirPropietarioOAdmin(n.getUsuario() != null ? n.getUsuario().getIdUsuario() : null);
        return n;
    }
}
