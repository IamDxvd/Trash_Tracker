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
@RequestMapping("/api/cuenta-vinculada")
@PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
@RequiredArgsConstructor
public class CuentaVinculadaController {
    private final CuentaVinculadaService servicio;
    private final CuentaVinculadaRepository repositorio;
    private final AccesoIntegracion acceso;

    @PostMapping({INSERTAR, REGISTRAR})
    public ResponseEntity<CuentaVinculadaRespuesta> guardar(@RequestBody CuentaVinculadaDTO dto) {
        dto.setUsuarioId(acceso.usuarioDestino(dto.getUsuarioId()));
        return new ResponseEntity<>(CuentaVinculadaRespuesta.de(servicio.guardar(dto)), HttpStatus.CREATED);
    }

    @GetMapping({LISTAR, LISTADO})
    public List<CuentaVinculadaRespuesta> listar() {
        List<CuentaVinculada> lista = acceso.esAdmin() ? servicio.listarTodos()
                : repositorio.findByUsuarioIdUsuario(acceso.usuarioActualId());
        return mapear(lista, CuentaVinculadaRespuesta::de);
    }

    @GetMapping({BUSCAR, BUSCAR_ANTIGUO})
    public CuentaVinculadaRespuesta buscarPorId(@PathVariable Long id) {
        return CuentaVinculadaRespuesta.de(obtenerPropia(id));
    }

    @PutMapping({ACTUALIZAR, MODIFICAR})
    public CuentaVinculadaRespuesta actualizar(@PathVariable Long id, @RequestBody CuentaVinculadaDTO dto) {
        obtenerPropia(id);
        if (!acceso.esAdmin()) dto.setUsuarioId(null);
        return CuentaVinculadaRespuesta.de(servicio.actualizar(id, dto));
    }

    @DeleteMapping({ELIMINAR, BORRAR})
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        obtenerPropia(id);
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private CuentaVinculada obtenerPropia(Long id) {
        CuentaVinculada c = o404(servicio.buscarPorId(id), "Cuenta vinculada", id);
        acceso.exigirPropietarioOAdmin(c.getUsuario() != null ? c.getUsuario().getIdUsuario() : null);
        return c;
    }
}
