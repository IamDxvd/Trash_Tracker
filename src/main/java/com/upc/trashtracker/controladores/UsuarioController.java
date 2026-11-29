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
@RequestMapping("/api/usuario")
@PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
@RequiredArgsConstructor
public class UsuarioController {
    private final UsuarioService servicio;
    private final AccesoIntegracion acceso;

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PostMapping({INSERTAR, REGISTRAR})
    public ResponseEntity<UsuarioRespuesta> guardar(@RequestBody Usuario usuario) {
        usuario.setIdUsuario(null);
        return new ResponseEntity<>(UsuarioRespuesta.de(servicio.guardar(usuario)), HttpStatus.CREATED);
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @GetMapping({LISTAR, LISTADO})
    public List<UsuarioRespuesta> listar() {
        return mapear(servicio.listarTodos(), UsuarioRespuesta::de);
    }

    /** Perfil del usuario que inicio sesion (lo usa el frontend tras el login). */
    @GetMapping("/yo")
    public UsuarioRespuesta yo() {
        Long id = acceso.usuarioActualId();
        return UsuarioRespuesta.de(o404(servicio.buscarPorId(id), "Usuario", id));
    }

    /** Cada usuario solo puede ver su propio perfil; el administrador puede ver cualquiera. */
    @GetMapping({BUSCAR, BUSCAR_ANTIGUO})
    public UsuarioRespuesta buscarPorId(@PathVariable Long id) {
        acceso.exigirPropietarioOAdmin(id);
        return UsuarioRespuesta.de(o404(servicio.buscarPorId(id), "Usuario", id));
    }

    @PutMapping({ACTUALIZAR, MODIFICAR})
    public UsuarioRespuesta actualizar(@PathVariable Long id, @RequestBody ActualizarPerfilDTO datos) {
        o404(servicio.buscarPorId(id), "Usuario", id);
        acceso.exigirPropietarioOAdmin(id);
        return UsuarioRespuesta.de(servicio.actualizarPerfil(id, datos.getNombre(), datos.getIdiomaPreferido()));
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @DeleteMapping({ELIMINAR, BORRAR})
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
