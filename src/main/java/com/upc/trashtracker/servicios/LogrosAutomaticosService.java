package com.upc.trashtracker.servicios;

import com.upc.trashtracker.entidades.LogroUsuario;
import com.upc.trashtracker.repositorio.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LogrosAutomaticosService {
    private final UsuarioRepository usuarios;
    private final LogroRepository logros;
    private final LogroUsuarioRepository obtenidos;
    private final ReporteRepository reportes;
    private final AsistenciaEventoRepository asistencias;

    @Transactional
    public void evaluar(Long usuarioId) {
        var usuario = usuarios.buscarParaActualizar(usuarioId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Usuario no encontrado."));
        var existentes = obtenidos.findByUsuarioIdUsuario(usuarioId).stream()
                .filter(l -> l.getLogro() != null).map(l -> l.getLogro().getIdLogro()).collect(Collectors.toSet());
        long publicados = reportes.countByUsuarioIdUsuario(usuarioId);
        long resueltos = reportes.countByUsuarioIdUsuarioAndEstado(usuarioId, "LIMPIADO");
        long presencias = asistencias.contarAsistenciasReales(usuarioId, LocalDate.now());
        for (var logro : logros.findAll()) {
            if (existentes.contains(logro.getIdLogro()) || logro.getTipoCriterio() == null
                    || logro.getCantidadObjetivo() == null || logro.getCantidadObjetivo() <= 0) continue;
            long avance = switch (logro.getTipoCriterio()) {
                case REPORTES_PUBLICADOS -> publicados;
                case REPORTES_RESUELTOS -> resueltos;
                case ASISTENCIAS_VERIFICADAS -> presencias;
            };
            if (avance < logro.getCantidadObjetivo()) continue;
            LogroUsuario nuevo = new LogroUsuario();
            nuevo.setUsuario(usuario);
            nuevo.setLogro(logro);
            nuevo.setFechaObtenido(LocalDate.now());
            obtenidos.save(nuevo);
            existentes.add(logro.getIdLogro());
        }
    }
}
