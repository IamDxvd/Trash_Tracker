package com.upc.trashtracker.servicios;

import java.util.Optional;
import com.upc.trashtracker.dto.ReporteRequest;
import com.upc.trashtracker.dto.ReporteResponse;
import com.upc.trashtracker.entidades.Notificacion;
import com.upc.trashtracker.entidades.Reporte;
import com.upc.trashtracker.entidades.TipoResiduo;
import com.upc.trashtracker.entidades.Usuario;
import com.upc.trashtracker.repositorio.NotificacionRepository;
import com.upc.trashtracker.repositorio.ReporteRepository;
import com.upc.trashtracker.repositorio.TipoResiduoRepository;
import com.upc.trashtracker.repositorio.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ReporteService {

    @Autowired
    private ReporteRepository reporteRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TipoResiduoRepository tipoResiduoRepository;

    @Autowired
    private NotificacionRepository notificacionRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private PuntosAccionService puntosAccionService;
    @Autowired
    private LogrosAutomaticosService logrosAutomaticos;

    @Autowired
    private jakarta.persistence.EntityManager entityManager;

    private static final String ESTADO_INICIAL = "ACTIVO";

    /**
     * HU021 + HU022 + HU023 + HU026: crea un reporte con su evidencia fotográfica,
     * descripción, tipo de residuo, ubicación (lat/lng) y marca de tiempo automática.
     */
    @Transactional
    public ReporteResponse crearReporte(MultipartFile foto, ReporteRequest request) {
        Usuario usuario = usuarioRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "No existe el usuario con id " + request.getUsuarioId()));

        TipoResiduo tipoResiduo = tipoResiduoRepository.findById(request.getTipoResiduoId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "No existe el tipo de residuo con id " + request.getTipoResiduoId()));

        // HU021: se guarda la evidencia fotográfica y se obtiene su URL pública
        String fotoUrl = fileStorageService.guardarFoto(foto);

        Reporte reporte = new Reporte();
        reporte.setUsuario(usuario);
        reporte.setTipoResiduo(tipoResiduo);
        reporte.setDescripcion(request.getDescripcion());       // HU022
        reporte.setLatitud(request.getLatitud());               // HU026
        reporte.setLongitud(request.getLongitud());              // HU026
        reporte.setFotoUrl(fotoUrl);
        reporte.setEstado(ESTADO_INICIAL);
        reporte.setFechaHora(LocalDateTime.now());               // HU023: fecha/hora automática del servidor

        Reporte guardado = reporteRepository.saveAndFlush(reporte);
        logrosAutomaticos.evaluar(usuario.getIdUsuario());
        return toResponse(guardado);
    }

    /**
     * HU024: historial de reportes del usuario autenticado.
     * El controlador toma el usuario del JWT (un administrador puede consultar otro).
     */
    public List<ReporteResponse> listarPorUsuario(Long usuarioId) {
        return reporteRepository.findByUsuarioIdUsuarioOrderByFechaHoraDesc(usuarioId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * HU028: eliminar un reporte propio. Verifica que quien elimina sea el dueño.
     */
    @Transactional
    public void eliminarReporte(Long idReporte, Long usuarioId, boolean esAdmin) {
        Reporte reporte = reporteRepository.buscarParaActualizar(idReporte)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No existe el reporte con id " + idReporte));

        if (!esAdmin && (reporte.getUsuario() == null || !reporte.getUsuario().getIdUsuario().equals(usuarioId))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No puedes eliminar un reporte que no te pertenece.");
        }

        fileStorageService.eliminarFotoTrasConfirmar(reporte.getFotoUrl());
        reporteRepository.deleteById(idReporte);
    }

    /**
     * HU030: notificación de confirmación al enviar un reporte.
     * Se invoca aparte de la creación (POST /api/reportes/notificar-confirmacion/{id})
     * para permitir reintentos desde el frontend si el push/correo falla.
     */
    @Transactional
    public Notificacion enviarConfirmacion(Long idReporte) {
        Reporte reporte = reporteRepository.findById(idReporte)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No existe el reporte con id " + idReporte));

        Notificacion notificacion = new Notificacion();
        notificacion.setUsuario(reporte.getUsuario());
        notificacion.setTipo("CONFIRMACION_REPORTE");
        notificacion.setContenido("Tu reporte #" + reporte.getIdReporte() +
                " fue registrado correctamente y ya está visible en el mapa comunitario.");
        notificacion.setLeido(false);
        notificacion.setFecha(LocalDateTime.now());

        return notificacionRepository.save(notificacion);
    }

    // ------------------------------------------------------------------
    private ReporteResponse toResponse(Reporte r) {
        return new ReporteResponse(
                r.getIdReporte(),
                r.getDescripcion(),
                r.getFotoUrl(),
                r.getLatitud(),
                r.getLongitud(),
                r.getEstado(),
                r.getFechaHora(),
                r.getUsuario() != null ? r.getUsuario().getIdUsuario() : null,
                r.getUsuario() != null ? r.getUsuario().getNombre() : null,
                r.getTipoResiduo() != null ? r.getTipoResiduo().getIdTipoResiduo() : null,
                r.getTipoResiduo() != null ? r.getTipoResiduo().getNombre() : null
        );
    }

    // Funciones adicionales integradas del backend unificado.
    private static final java.util.Set<String> ESTADOS = java.util.Set.of("ACTIVO", "EN_PROCESO", "LIMPIADO");

    public Optional<Reporte> buscarPorId(Long id) {
        return reporteRepository.findById(id);
    }

    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMINISTRADOR')")
    public ReporteResponse guardarAdmin(com.upc.trashtracker.dto.ReporteAdminDTO dto) {
        if (dto.getUsuarioId() == null) {
            throw new IllegalArgumentException("El usuarioId es obligatorio");
        }
        Reporte reporte = new Reporte();
        reporte.setUsuario(usuarioRepository.findById(dto.getUsuarioId())
                .orElseThrow(() -> new EntityNotFoundException("No existe el usuario con id " + dto.getUsuarioId())));
        reporte.setFechaHora(LocalDateTime.now());
        reporte.setEstado(ESTADO_INICIAL);
        aplicar(reporte, dto);
        reporteRepository.saveAndFlush(reporte);
        puntosAccionService.acreditarReporteResuelto(reporte);
        return guardarConLogros(reporte);
    }

    /** Solo cambia los campos enviados; el autor y la foto se conservan. */
    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMINISTRADOR')")
    public ReporteResponse actualizarAdmin(Long id, com.upc.trashtracker.dto.ReporteAdminDTO dto) {
        Reporte reporte = buscarParaActualizar404(id);
        aplicar(reporte, dto);
        if (dto.getEstado() != null) puntosAccionService.acreditarReporteResuelto(reporte);
        return guardarConLogros(reporte);
    }

    private void aplicar(Reporte reporte, com.upc.trashtracker.dto.ReporteAdminDTO dto) {
        if (dto.getDescripcion() != null) reporte.setDescripcion(dto.getDescripcion());
        if (dto.getLatitud() != null) reporte.setLatitud(dto.getLatitud());
        if (dto.getLongitud() != null) reporte.setLongitud(dto.getLongitud());
        if (dto.getEstado() != null) reporte.setEstado(validarEstado(dto.getEstado()));
        if (dto.getTipoResiduoId() != null) {
            reporte.setTipoResiduo(tipoResiduoRepository.findById(dto.getTipoResiduoId())
                    .orElseThrow(() -> new EntityNotFoundException("No existe el tipo de residuo con id " + dto.getTipoResiduoId())));
        }
    }

    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMINISTRADOR')")
    public void eliminar(Long id) {
        Reporte reporte = buscarParaActualizar404(id);
        fileStorageService.eliminarFotoTrasConfirmar(reporte.getFotoUrl());
        reporteRepository.deleteById(id);
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
    public List<ReporteResponse> listarMapa() {
        return reporteRepository.findAll().stream().map(this::toResponse).toList();
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
    public List<ReporteResponse> filtrarPorTipo(String tipo) {
        return reporteRepository.findByTipoResiduoNombre(tipo).stream().map(this::toResponse).toList();
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
    public List<ReporteResponse> buscar(String texto) {
        return reporteRepository.findByDescripcionContainingIgnoreCase(texto).stream().map(this::toResponse).toList();
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
    public ReporteResponse detalle(Long id) {
        return toResponse(buscar404(id));
    }

    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMINISTRADOR')")
    public ReporteResponse marcarLimpio(Long id) {
        Reporte reporte = buscarParaActualizar404(id);
        reporte.setEstado("LIMPIADO");
        puntosAccionService.acreditarReporteResuelto(reporte);
        return guardarConLogros(reporte);
    }

    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMINISTRADOR')")
    public ReporteResponse actualizarEstado(Long id, String estado) {
        Reporte reporte = buscarParaActualizar404(id);
        reporte.setEstado(validarEstado(estado));
        puntosAccionService.acreditarReporteResuelto(reporte);
        return guardarConLogros(reporte);
    }

    private static String validarEstado(String estado) {
        if (estado == null || !ESTADOS.contains(estado)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado permitido: ACTIVO, EN_PROCESO o LIMPIADO");
        }
        return estado;
    }

    private Reporte buscar404(Long id) {
        return reporteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe el reporte con id " + id));
    }

    private ReporteResponse guardarConLogros(Reporte reporte) {
        reporteRepository.saveAndFlush(reporte);
        if (reporte.getUsuario() != null) logrosAutomaticos.evaluar(reporte.getUsuario().getIdUsuario());
        return toResponse(reporte);
    }

    private Reporte buscarParaActualizar404(Long id) {
        Reporte reporte = reporteRepository.buscarParaActualizar(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe el reporte con id " + id));
        entityManager.refresh(reporte, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
        return reporte;
    }
}
