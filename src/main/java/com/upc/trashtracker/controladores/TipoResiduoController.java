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
@RequestMapping("/api/tipo-residuo")
@PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
@RequiredArgsConstructor
public class TipoResiduoController {
    private final TipoResiduoService servicio;
    private final ReporteRepository reportes;

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PostMapping({INSERTAR, REGISTRAR})
    public ResponseEntity<TipoResiduoRespuesta> guardar(@RequestBody TipoResiduoDTO dto) {
        if (dto.getNombre() == null || dto.getNombre().isBlank()) throw new IllegalArgumentException("El nombre es obligatorio");
        return new ResponseEntity<>(TipoResiduoRespuesta.de(servicio.crear(dto.getNombre())), HttpStatus.CREATED);
    }

    @GetMapping({LISTAR, LISTADO})
    public List<TipoResiduoRespuesta> listar() {
        return mapear(servicio.listarTodos(), TipoResiduoRespuesta::de);
    }

    @GetMapping({BUSCAR, BUSCAR_ANTIGUO})
    public TipoResiduoRespuesta buscarPorId(@PathVariable Long id) {
        return TipoResiduoRespuesta.de(o404(servicio.buscarPorId(id), "Tipo de residuo", id));
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PutMapping({ACTUALIZAR, MODIFICAR})
    public TipoResiduoRespuesta actualizar(@PathVariable Long id, @RequestBody TipoResiduoDTO dto) {
        if (dto.getNombre() == null || dto.getNombre().isBlank()) throw new IllegalArgumentException("El nombre es obligatorio");
        o404(servicio.buscarPorId(id), "Tipo de residuo", id);
        return TipoResiduoRespuesta.de(servicio.actualizarNombre(id, dto.getNombre()));
    }

    /** No se borra un tipo que tiene reportes (antes se borraban los reportes en cascada). */
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @DeleteMapping({ELIMINAR, BORRAR})
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        o404(servicio.buscarPorId(id), "Tipo de residuo", id);
        if (reportes.existsByTipoResiduoIdTipoResiduo(id)) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar un tipo de residuo que tiene reportes");
        }
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
