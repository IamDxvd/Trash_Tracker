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
@RequestMapping("/api/dispositivo-conocido")
@PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
@RequiredArgsConstructor
public class DispositivoConocidoController {
    private final DispositivoConocidoService servicio;
    private final DispositivoConocidoRepository repositorio;
    private final AccesoIntegracion acceso;

    @PostMapping({INSERTAR, REGISTRAR})
    public ResponseEntity<DispositivoConocidoRespuesta> guardar(@RequestBody DispositivoConocidoDTO dto) {
        dto.setUsuarioId(acceso.usuarioDestino(dto.getUsuarioId()));
        return new ResponseEntity<>(DispositivoConocidoRespuesta.de(servicio.guardar(dto)), HttpStatus.CREATED);
    }

    @GetMapping({LISTAR, LISTADO})
    public List<DispositivoConocidoRespuesta> listar() {
        List<DispositivoConocido> lista = acceso.esAdmin() ? servicio.listarTodos()
                : repositorio.findByUsuarioIdUsuario(acceso.usuarioActualId());
        return mapear(lista, DispositivoConocidoRespuesta::de);
    }

    @GetMapping({BUSCAR, BUSCAR_ANTIGUO})
    public DispositivoConocidoRespuesta buscarPorId(@PathVariable Long id) {
        return DispositivoConocidoRespuesta.de(obtenerPropio(id));
    }

    @PutMapping({ACTUALIZAR, MODIFICAR})
    public DispositivoConocidoRespuesta actualizar(@PathVariable Long id, @RequestBody DispositivoConocidoDTO dto) {
        obtenerPropio(id);
        if (!acceso.esAdmin()) dto.setUsuarioId(null);
        return DispositivoConocidoRespuesta.de(servicio.actualizar(id, dto));
    }

    @DeleteMapping({ELIMINAR, BORRAR})
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        obtenerPropio(id);
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private DispositivoConocido obtenerPropio(Long id) {
        DispositivoConocido d = o404(servicio.buscarPorId(id), "Dispositivo conocido", id);
        acceso.exigirPropietarioOAdmin(d.getUsuario() != null ? d.getUsuario().getIdUsuario() : null);
        return d;
    }
}
