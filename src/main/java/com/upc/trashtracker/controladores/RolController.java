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
@RequestMapping("/api/rol")
@PreAuthorize("hasRole('ADMINISTRADOR')")
@RequiredArgsConstructor
public class RolController {
    private final RolService servicio;
    private final UsuarioRepository usuarios;

    @PostMapping({INSERTAR, REGISTRAR})
    public ResponseEntity<RolRespuesta> guardar(@RequestBody RolDTO dto) {
        if (dto.getNombreRol() == null || dto.getNombreRol().isBlank()) throw new IllegalArgumentException("El nombre del rol es obligatorio");
        return new ResponseEntity<>(RolRespuesta.de(servicio.crear(dto.getNombreRol(), dto.getDescripcion())), HttpStatus.CREATED);
    }

    @GetMapping({LISTAR, LISTADO})
    public List<RolRespuesta> listar() {
        return mapear(servicio.listarTodos(), RolRespuesta::de);
    }

    @GetMapping({BUSCAR, BUSCAR_ANTIGUO})
    public RolRespuesta buscarPorId(@PathVariable Long id) {
        return RolRespuesta.de(o404(servicio.buscarPorId(id), "Rol", id));
    }

    @PutMapping({ACTUALIZAR, MODIFICAR})
    public RolRespuesta actualizar(@PathVariable Long id, @RequestBody RolDTO dto) {
        if (dto.getNombreRol() == null || dto.getNombreRol().isBlank()) throw new IllegalArgumentException("El nombre del rol es obligatorio");
        o404(servicio.buscarPorId(id), "Rol", id);
        return RolRespuesta.de(servicio.actualizarDatos(id, dto.getNombreRol(), dto.getDescripcion()));
    }

    /** No se borra un rol que todavia tiene usuarios (antes se borraban los usuarios en cascada). */
    @DeleteMapping({ELIMINAR, BORRAR})
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        o404(servicio.buscarPorId(id), "Rol", id);
        if (usuarios.existsByRolIdRol(id)) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar un rol que tiene usuarios asignados");
        }
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
