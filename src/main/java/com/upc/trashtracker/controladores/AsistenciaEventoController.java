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
@RequestMapping("/api/asistencia-evento")
@PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
@RequiredArgsConstructor
public class AsistenciaEventoController {
    private final AsistenciaEventoService servicio;
    private final AsistenciaEventoRepository repositorio;
    private final AccesoIntegracion acceso;

    @PostMapping({INSERTAR, REGISTRAR})
    public ResponseEntity<AsistenciaEventoRespuesta> guardar(@RequestBody AsistenciaEventoDTO dto) {
        dto.setUsuarioId(acceso.usuarioDestino(dto.getUsuarioId()));
        return new ResponseEntity<>(AsistenciaEventoRespuesta.de(servicio.guardar(dto)), HttpStatus.CREATED);
    }

    @GetMapping({LISTAR, LISTADO})
    public List<AsistenciaEventoRespuesta> listar() {
        List<AsistenciaEvento> lista = acceso.esAdmin() ? servicio.listarTodos()
                : repositorio.findByUsuarioIdUsuario(acceso.usuarioActualId());
        return mapear(lista, AsistenciaEventoRespuesta::de);
    }

    @GetMapping({BUSCAR, BUSCAR_ANTIGUO})
    public AsistenciaEventoRespuesta buscarPorId(@PathVariable Long id) {
        return AsistenciaEventoRespuesta.de(obtenerPropia(id));
    }

    @PutMapping({ACTUALIZAR, MODIFICAR})
    public AsistenciaEventoRespuesta actualizar(@PathVariable Long id, @RequestBody AsistenciaEventoDTO dto) {
        obtenerPropia(id);
        if (!acceso.esAdmin()) {
            dto.setUsuarioId(null);
            dto.setEventoId(null);
        }
        return AsistenciaEventoRespuesta.de(servicio.actualizar(id, dto));
    }

    @DeleteMapping({ELIMINAR, BORRAR})
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        obtenerPropia(id);
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private AsistenciaEvento obtenerPropia(Long id) {
        AsistenciaEvento a = o404(servicio.buscarPorId(id), "Asistencia", id);
        acceso.exigirPropietarioOAdmin(a.getUsuario() != null ? a.getUsuario().getIdUsuario() : null);
        return a;
    }
}
