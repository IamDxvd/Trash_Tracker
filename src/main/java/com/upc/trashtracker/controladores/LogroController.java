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
@RequestMapping("/api/logro")
@PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
@RequiredArgsConstructor
public class LogroController {
    private final LogroService servicio;

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PostMapping({INSERTAR, REGISTRAR})
    public ResponseEntity<LogroRespuesta> guardar(@RequestBody LogroDTO dto) {
        return new ResponseEntity<>(LogroRespuesta.de(servicio.guardar(dto)), HttpStatus.CREATED);
    }

    @GetMapping({LISTAR, LISTADO})
    public List<LogroRespuesta> listar() {
        return mapear(servicio.listarTodos(), LogroRespuesta::de);
    }

    @GetMapping({BUSCAR, BUSCAR_ANTIGUO})
    public LogroRespuesta buscarPorId(@PathVariable Long id) {
        return LogroRespuesta.de(o404(servicio.buscarPorId(id), "Logro", id));
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PutMapping({ACTUALIZAR, MODIFICAR})
    public LogroRespuesta actualizar(@PathVariable Long id, @RequestBody LogroDTO dto) {
        return LogroRespuesta.de(servicio.actualizar(id, dto));
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @DeleteMapping({ELIMINAR, BORRAR})
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        o404(servicio.buscarPorId(id), "Logro", id);
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
