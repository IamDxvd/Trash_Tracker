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
@RequestMapping("/api/pregunta-frecuente")
@PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
@RequiredArgsConstructor
public class PreguntaFrecuenteController {
    private final PreguntaFrecuenteService servicio;

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PostMapping({INSERTAR, REGISTRAR})
    public ResponseEntity<PreguntaFrecuenteRespuesta> guardar(@RequestBody PreguntaFrecuenteDTO dto) {
        return new ResponseEntity<>(PreguntaFrecuenteRespuesta.de(servicio.guardar(dto)), HttpStatus.CREATED);
    }

    @GetMapping({LISTAR, LISTADO})
    public List<PreguntaFrecuenteRespuesta> listar() {
        return mapear(servicio.listarTodos(), PreguntaFrecuenteRespuesta::de);
    }

    @GetMapping({BUSCAR, BUSCAR_ANTIGUO})
    public PreguntaFrecuenteRespuesta buscarPorId(@PathVariable Long id) {
        return PreguntaFrecuenteRespuesta.de(o404(servicio.buscarPorId(id), "Pregunta frecuente", id));
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PutMapping({ACTUALIZAR, MODIFICAR})
    public PreguntaFrecuenteRespuesta actualizar(@PathVariable Long id, @RequestBody PreguntaFrecuenteDTO dto) {
        return PreguntaFrecuenteRespuesta.de(servicio.actualizar(id, dto));
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @DeleteMapping({ELIMINAR, BORRAR})
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        o404(servicio.buscarPorId(id), "Pregunta frecuente", id);
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
