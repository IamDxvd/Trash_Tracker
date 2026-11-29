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
@RequestMapping("/api/recompensa")
@PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
@RequiredArgsConstructor
public class RecompensaController {
    private final RecompensaService servicio;

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PostMapping({INSERTAR, REGISTRAR})
    public ResponseEntity<RecompensaRespuesta> guardar(@RequestBody RecompensaDTO dto) {
        validar(dto);
        return new ResponseEntity<>(RecompensaRespuesta.de(servicio.guardar(dto)), HttpStatus.CREATED);
    }

    @GetMapping({LISTAR, LISTADO})
    public List<RecompensaRespuesta> listar() {
        return mapear(servicio.listarTodos(), RecompensaRespuesta::de);
    }

    @GetMapping({BUSCAR, BUSCAR_ANTIGUO})
    public RecompensaRespuesta buscarPorId(@PathVariable Long id) {
        return RecompensaRespuesta.de(o404(servicio.buscarPorId(id), "Recompensa", id));
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PutMapping({ACTUALIZAR, MODIFICAR})
    public RecompensaRespuesta actualizar(@PathVariable Long id, @RequestBody RecompensaDTO dto) {
        validar(dto);
        return RecompensaRespuesta.de(o404(servicio.actualizar(id, dto), "Recompensa", id));
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @DeleteMapping({ELIMINAR, BORRAR})
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        o404(servicio.buscarPorId(id), "Recompensa", id);
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private static void validar(RecompensaDTO dto) {
        if (dto.getNombre() == null || dto.getNombre().isBlank()) throw new IllegalArgumentException("El nombre es obligatorio");
        if (dto.getCostoPuntos() == null || dto.getCostoPuntos() <= 0) throw new IllegalArgumentException("El costo en puntos debe ser mayor que 0");
        if (dto.getStock() == null || dto.getStock() < 0) throw new IllegalArgumentException("El stock no puede ser negativo");
    }
}
