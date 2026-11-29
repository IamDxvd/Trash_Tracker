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
@RequestMapping("/api/canje")
@PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
@RequiredArgsConstructor
public class CanjeController {
    private final CanjeService servicio;
    private final CanjeRepository repositorio;
    private final AccesoIntegracion acceso;

    /** Alta manual sin descontar puntos: solo administradores. Los ciudadanos usan /realizar-canje. */
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PostMapping({INSERTAR, REGISTRAR})
    public ResponseEntity<CanjeRespuesta> guardar(@RequestBody CanjeDTO dto) {
        return new ResponseEntity<>(CanjeRespuesta.de(servicio.guardar(dto)), HttpStatus.CREATED);
    }

    @GetMapping({LISTAR, LISTADO})
    public List<CanjeRespuesta> listar() {
        List<Canje> lista = acceso.esAdmin() ? servicio.listarTodos()
                : repositorio.findByUsuarioIdUsuario(acceso.usuarioActualId());
        return mapear(lista, CanjeRespuesta::de);
    }

    @GetMapping({BUSCAR, BUSCAR_ANTIGUO})
    public CanjeRespuesta buscarPorId(@PathVariable Long id) {
        Canje c = o404(servicio.buscarPorId(id), "Canje", id);
        acceso.exigirPropietarioOAdmin(c.getUsuario() != null ? c.getUsuario().getIdUsuario() : null);
        return CanjeRespuesta.de(c);
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PutMapping({ACTUALIZAR, MODIFICAR})
    public CanjeRespuesta actualizar(@PathVariable Long id, @RequestBody CanjeDTO dto) {
        return CanjeRespuesta.de(servicio.actualizar(id, dto));
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @DeleteMapping({ELIMINAR, BORRAR})
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        o404(servicio.buscarPorId(id), "Canje", id);
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/realizar-canje")
    public ResponseEntity<CanjeResponseDTO> realizarCanje(@RequestBody CanjeRequestDTO request) {
        return new ResponseEntity<>(servicio.realizarCanje(request), HttpStatus.CREATED);
    }
}
