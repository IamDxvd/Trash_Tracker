package com.upc.trashtracker.controladores;

import com.upc.trashtracker.dto.ReporteAdminDTO;
import com.upc.trashtracker.dto.ReporteRequest;
import com.upc.trashtracker.dto.ReporteResponse;
import com.upc.trashtracker.dto.respuesta.NotificacionRespuesta;
import com.upc.trashtracker.entidades.Reporte;
import com.upc.trashtracker.security.services.AccesoIntegracion;
import com.upc.trashtracker.servicios.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.Valid;

import java.util.List;

import static com.upc.trashtracker.controladores.Rutas.*;

/**
 * Reportes de residuos. La ruta oficial es /api/reportes; /api/reports se mantiene como alias
 * para no romper el frontend actual.
 */
@RestController
@RequestMapping({"/api/reportes", "/api/reports"})
@PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;
    private final AccesoIntegracion acceso;

    /** El autor es el usuario del JWT; usuarioId es opcional y solo un administrador puede indicar otro. */
    @PostMapping(value = {INSERTAR, REGISTRAR}, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ReporteResponse> crear(
            @RequestParam("foto") MultipartFile foto,
            @Valid @ParameterObject @ModelAttribute ReporteRequest request) {
        request.setUsuarioId(acceso.usuarioDestino(request.getUsuarioId()));
        return new ResponseEntity<>(reporteService.crearReporte(foto, request), HttpStatus.CREATED);
    }

    /** Historial de reportes propios. */
    @GetMapping({LISTAR, LISTADO})
    public List<ReporteResponse> misReportes(@RequestParam(required = false) Long usuarioId) {
        return reporteService.listarPorUsuario(acceso.usuarioDestino(usuarioId));
    }

    /** Elimina un reporte propio (o cualquiera, si es administrador). usuarioId ya no hace falta. */
    @DeleteMapping({ELIMINAR, BORRAR})
    public ResponseEntity<Void> eliminarPropio(@PathVariable("id") Long idReporte,
                                               @RequestParam(required = false) Long usuarioId) {
        reporteService.eliminarReporte(idReporte, acceso.usuarioActualId(), acceso.esAdmin());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/notificar-confirmacion/{id}")
    public ResponseEntity<NotificacionRespuesta> notificarConfirmacion(@PathVariable("id") Long idReporte) {
        Reporte r = o404(reporteService.buscarPorId(idReporte), "Reporte", idReporte);
        acceso.exigirPropietarioOAdmin(r.getUsuario() != null ? r.getUsuario().getIdUsuario() : null);
        return new ResponseEntity<>(NotificacionRespuesta.de(reporteService.enviarConfirmacion(idReporte)), HttpStatus.CREATED);
    }

    // ---- Administracion (solo ADMINISTRADOR, se valida en el servicio)

    @PostMapping
    public ResponseEntity<ReporteResponse> guardar(@Valid @RequestBody ReporteAdminDTO dto) {
        return new ResponseEntity<>(reporteService.guardarAdmin(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ReporteResponse actualizar(@PathVariable Long id, @Valid @RequestBody ReporteAdminDTO dto) {
        return reporteService.actualizarAdmin(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        reporteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/admin/{id}/limpiar")
    public ReporteResponse limpiar(@PathVariable Long id) {
        return reporteService.marcarLimpio(id);
    }

    @PatchMapping("/admin/{id}/estado")
    public ReporteResponse estado(@PathVariable Long id, @RequestParam String estado) {
        return reporteService.actualizarEstado(id, estado);
    }

    // ---- Mapa comunitario (lectura para cualquier usuario autenticado)

    @GetMapping
    public List<ReporteResponse> listarTodos() {
        return reporteService.listarMapa();
    }

    @GetMapping({"/{id}", "/mapa/{id}", BUSCAR})
    public ReporteResponse buscarPorId(@PathVariable Long id) {
        return reporteService.detalle(id);
    }

    @GetMapping({"/mapa", "/mapa/todos"})
    public List<ReporteResponse> mapa(@RequestParam(required = false) String tipo) {
        return tipo != null ? reporteService.filtrarPorTipo(tipo) : reporteService.listarMapa();
    }

    @GetMapping("/mapa/buscar")
    public List<ReporteResponse> buscarMapa(@RequestParam String texto) {
        return reporteService.buscar(texto);
    }
}
