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
@RequestMapping("/api/logro-usuario")
@PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
@RequiredArgsConstructor
public class LogroUsuarioController {
    private final LogroUsuarioService servicio;
    private final LogrosAutomaticosService automaticos;

    @PostMapping("/usuario/evaluar")
    public ResponseEntity<Void> evaluarPropios() {
        automaticos.evaluar(acceso.usuarioActualId());
        return ResponseEntity.noContent().build();
    }
    private final LogroUsuarioRepository repositorio;
    private final AccesoIntegracion acceso;

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PostMapping({INSERTAR, REGISTRAR})
    public ResponseEntity<LogroUsuarioRespuesta> guardar(@RequestBody LogroUsuarioDTO dto) {
        return new ResponseEntity<>(LogroUsuarioRespuesta.de(servicio.guardar(dto)), HttpStatus.CREATED);
    }

    @GetMapping({LISTAR, LISTADO})
    public List<LogroUsuarioRespuesta> listar() {
        List<LogroUsuario> lista = acceso.esAdmin() ? servicio.listarTodos()
                : repositorio.findByUsuarioIdUsuario(acceso.usuarioActualId());
        return mapear(lista, LogroUsuarioRespuesta::de);
    }

    @GetMapping({BUSCAR, BUSCAR_ANTIGUO})
    public LogroUsuarioRespuesta buscarPorId(@PathVariable Long id) {
        LogroUsuario l = o404(servicio.buscarPorId(id), "Logro de usuario", id);
        acceso.exigirPropietarioOAdmin(l.getUsuario() != null ? l.getUsuario().getIdUsuario() : null);
        return LogroUsuarioRespuesta.de(l);
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PutMapping({ACTUALIZAR, MODIFICAR})
    public LogroUsuarioRespuesta actualizar(@PathVariable Long id, @RequestBody LogroUsuarioDTO dto) {
        return LogroUsuarioRespuesta.de(servicio.actualizar(id, dto));
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @DeleteMapping({ELIMINAR, BORRAR})
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        o404(servicio.buscarPorId(id), "Logro de usuario", id);
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/usuario/desbloquear-logro")
    public ResponseEntity<LogroUsuarioResponseDTO> desbloquearLogro(@RequestBody DesbloquearLogroRequestDTO request) {
        return new ResponseEntity<>(servicio.desbloquearLogro(request), HttpStatus.CREATED);
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<LogroUsuarioResponseDTO> listarLogrosPorUsuario(@PathVariable Long idUsuario) {
        return servicio.listarLogrosPorUsuario(idUsuario);
    }
}
