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
@RequestMapping("/api/historial-puntos")
@PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
@RequiredArgsConstructor
public class HistorialPuntosController {
    private final HistorialPuntosService servicio;
    private final HistorialPuntosRepository repositorio;
    private final AccesoIntegracion acceso;

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PostMapping({INSERTAR, REGISTRAR})
    public ResponseEntity<HistorialPuntosRespuesta> guardar(@RequestBody HistorialPuntosDTO dto) {
        return new ResponseEntity<>(HistorialPuntosRespuesta.de(servicio.guardar(dto)), HttpStatus.CREATED);
    }

    @GetMapping({LISTAR, LISTADO})
    public List<HistorialPuntosRespuesta> listar() {
        List<HistorialPuntos> lista = acceso.esAdmin() ? servicio.listarTodos()
                : repositorio.findByUsuarioIdUsuario(acceso.usuarioActualId());
        return mapear(lista, HistorialPuntosRespuesta::de);
    }

    @GetMapping({BUSCAR, BUSCAR_ANTIGUO})
    public HistorialPuntosRespuesta buscarPorId(@PathVariable Long id) {
        HistorialPuntos h = o404(servicio.buscarPorId(id), "Historial de puntos", id);
        acceso.exigirPropietarioOAdmin(h.getUsuario() != null ? h.getUsuario().getIdUsuario() : null);
        return HistorialPuntosRespuesta.de(h);
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PutMapping({ACTUALIZAR, MODIFICAR})
    public HistorialPuntosRespuesta actualizar(@PathVariable Long id, @RequestBody HistorialPuntosDTO dto) {
        return HistorialPuntosRespuesta.de(servicio.actualizar(id, dto));
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @DeleteMapping({ELIMINAR, BORRAR})
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        o404(servicio.buscarPorId(id), "Historial de puntos", id);
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/agregar-puntos")
    public ResponseEntity<PuntosResponseDTO> insertarPuntos(@RequestBody PuntosRequestDTO request) {
        return new ResponseEntity<>(servicio.insertarPuntos(request), HttpStatus.CREATED);
    }
}
