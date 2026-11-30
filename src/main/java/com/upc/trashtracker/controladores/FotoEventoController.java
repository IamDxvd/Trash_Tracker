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
@RequestMapping("/api/foto-evento")
@PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
@RequiredArgsConstructor
public class FotoEventoController {
    private final FotoEventoService servicio;
    private final AccesoIntegracion acceso;

    /** Registrar una URL a mano es solo para administradores; los ciudadanos suben fotos en POST /api/evento/{id}/fotos. */
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PostMapping({INSERTAR, REGISTRAR})
    public ResponseEntity<FotoEventoRespuesta> guardar(@RequestBody FotoEventoDTO dto) {
        return new ResponseEntity<>(FotoEventoRespuesta.de(servicio.guardar(dto)), HttpStatus.CREATED);
    }

    @GetMapping({LISTAR, LISTADO})
    public List<FotoEventoRespuesta> listar() {
        return mapear(servicio.listarTodos(), FotoEventoRespuesta::de);
    }

    @GetMapping({BUSCAR, BUSCAR_ANTIGUO})
    public FotoEventoRespuesta buscarPorId(@PathVariable Long id) {
        return FotoEventoRespuesta.de(o404(servicio.buscarPorId(id), "Foto de evento", id));
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PutMapping({ACTUALIZAR, MODIFICAR})
    public FotoEventoRespuesta actualizar(@PathVariable Long id, @RequestBody FotoEventoDTO dto) {
        o404(servicio.buscarPorId(id), "Foto de evento", id);
        return FotoEventoRespuesta.de(servicio.actualizar(id, dto));
    }

    @DeleteMapping({ELIMINAR, BORRAR})
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        FotoEvento f = o404(servicio.buscarPorId(id), "Foto de evento", id);
        acceso.exigirPropietarioOAdmin(f.getUsuario() != null ? f.getUsuario().getIdUsuario() : null);
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
