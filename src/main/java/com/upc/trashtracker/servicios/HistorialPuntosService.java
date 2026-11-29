package com.upc.trashtracker.servicios;

import com.upc.trashtracker.dto.PuntosRequestDTO;
import com.upc.trashtracker.dto.PuntosResponseDTO;
import com.upc.trashtracker.dto.HistorialPuntosDTO;
import com.upc.trashtracker.entidades.HistorialPuntos;
import com.upc.trashtracker.entidades.Usuario;
import com.upc.trashtracker.repositorio.HistorialPuntosRepository;
import com.upc.trashtracker.repositorio.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

@Service
public class HistorialPuntosService {

    @Autowired
    private HistorialPuntosRepository historialPuntosRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Transactional
    public HistorialPuntos guardar(HistorialPuntosDTO historialPuntosDTO) {
        validarMovimiento(historialPuntosDTO.getCantidad(), historialPuntosDTO.getMotivo());
        if (historialPuntosDTO.getUsuarioId() == null) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,
                    "El usuario del movimiento es obligatorio.");
        }
        Usuario usuario = ajustarSaldos(Map.of(historialPuntosDTO.getUsuarioId(), historialPuntosDTO.getCantidad()))
                .get(historialPuntosDTO.getUsuarioId());
        HistorialPuntos historialPuntos = new HistorialPuntos();
        historialPuntos.setCantidad(historialPuntosDTO.getCantidad());
        historialPuntos.setMotivo(historialPuntosDTO.getMotivo());
        historialPuntos.setFecha(historialPuntosDTO.getFecha() != null ? historialPuntosDTO.getFecha() : LocalDateTime.now());
        historialPuntos.setUsuario(usuario);
        return historialPuntosRepository.save(historialPuntos);
    }

    public List<HistorialPuntos> listarTodos() {
        return historialPuntosRepository.findAll();
    }

    public Optional<HistorialPuntos> buscarPorId(Long id) {
        return historialPuntosRepository.findById(id);
    }

    @Transactional
    public HistorialPuntos actualizar(Long id, HistorialPuntosDTO historialPuntosDTO) {
        validarMovimiento(historialPuntosDTO.getCantidad(), historialPuntosDTO.getMotivo());
        if (historialPuntosDTO.getUsuarioId() == null) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,
                    "El usuario del movimiento es obligatorio.");
        }
        HistorialPuntos existente = historialPuntosRepository.buscarParaActualizar(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Historial de puntos no encontrado con ID: " + id));
        validarMovimientoExistente(existente);
        protegerMovimientoAutomatico(existente.getMotivo());

        Map<Long, Integer> deltas = new TreeMap<>();
        if (existente.getUsuario() != null) {
            deltas.merge(existente.getUsuario().getIdUsuario(), -existente.getCantidad(), (a, b) -> Math.addExact(a, b));
        }
        deltas.merge(historialPuntosDTO.getUsuarioId(), historialPuntosDTO.getCantidad(), (a, b) -> Math.addExact(a, b));
        Usuario nuevoUsuario = ajustarSaldos(deltas).get(historialPuntosDTO.getUsuarioId());

        existente.setCantidad(historialPuntosDTO.getCantidad());
        existente.setMotivo(historialPuntosDTO.getMotivo());
        existente.setUsuario(nuevoUsuario);
        if (historialPuntosDTO.getFecha() != null) existente.setFecha(historialPuntosDTO.getFecha());
        return historialPuntosRepository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        HistorialPuntos existente = historialPuntosRepository.buscarParaActualizar(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Historial de puntos no encontrado con ID: " + id));
        validarMovimientoExistente(existente);
        protegerMovimientoAutomatico(existente.getMotivo());
        ajustarSaldos(Map.of(existente.getUsuario().getIdUsuario(), -existente.getCantidad()));
        historialPuntosRepository.delete(existente);
    }

    // Funciones adicionales integradas del backend unificado.
    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMINISTRADOR')")
    public PuntosResponseDTO insertarPuntos(PuntosRequestDTO request) {
        if (request.getIdUsuario() == null || request.getPuntos() == null || request.getPuntos() <= 0 || request.getMotivo() == null || request.getMotivo().isBlank()) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Puntos positivos y motivo obligatorios");
        }
        protegerMovimientoAutomatico(request.getMotivo());
        Usuario usuario = ajustarSaldos(Map.of(request.getIdUsuario(), request.getPuntos())).get(request.getIdUsuario());

        // 1. Registrar en el historial
        HistorialPuntos historial = new HistorialPuntos();
        historial.setCantidad(request.getPuntos());
        historial.setMotivo(request.getMotivo());
        historial.setFecha(LocalDateTime.now());
        historial.setUsuario(usuario);
        historial = historialPuntosRepository.save(historial);

        int nuevoSaldo = usuario.getPuntosTotales();

        // 3. Retornar DTO con la respuesta limpia
        PuntosResponseDTO response = new PuntosResponseDTO();
        response.setIdHistorialPuntos(historial.getIdHistorialPuntos());
        response.setPuntosOtorgados(historial.getCantidad());
        response.setMotivo(historial.getMotivo());
        response.setFecha(historial.getFecha());
        response.setPuntosTotalesUsuario(nuevoSaldo);

        return response;
    }

    private void validarMovimiento(Integer cantidad, String motivo) {
        if (cantidad == null || cantidad == 0 || motivo == null || motivo.isBlank()) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,
                    "La cantidad distinta de cero y el motivo son obligatorios.");
        }
        protegerMovimientoAutomatico(motivo);
    }

    private void validarMovimientoExistente(HistorialPuntos movimiento) {
        if (movimiento.getUsuario() == null || movimiento.getCantidad() == null) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,
                    "El movimiento no tiene usuario o cantidad válidos y no se puede ajustar con seguridad.");
        }
    }

    private void protegerMovimientoAutomatico(String motivo) {
        if (motivo != null && (motivo.startsWith("Canje de Recompensa:")
                || motivo.startsWith("Reporte #")
                || motivo.startsWith("Reembolso por eliminación del canje #"))) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,
                    "Los movimientos generados automáticamente no se editan ni eliminan por separado.");
        }
    }

    private Map<Long, Usuario> ajustarSaldos(Map<Long, Integer> deltas) {
        Map<Long, Usuario> usuarios = new TreeMap<>();
        for (Long idUsuario : deltas.keySet()) {
            if (idUsuario != null && !usuarios.containsKey(idUsuario)) {
                Usuario usuario = usuarioRepository.buscarParaActualizar(idUsuario)
                        .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Usuario no encontrado con ID: " + idUsuario));
                usuarios.put(idUsuario, usuario);
            }
        }
        for (Map.Entry<Long, Integer> movimiento : deltas.entrySet()) {
            Usuario usuario = usuarios.get(movimiento.getKey());
            if (usuario == null) continue;
            int saldo = Math.addExact(usuario.getPuntosTotales() == null ? 0 : usuario.getPuntosTotales(), movimiento.getValue());
            if (saldo < 0) {
                throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,
                        "La operación dejaría el saldo del usuario en negativo.");
            }
            usuario.setPuntosTotales(saldo);
            usuario.setNivel(usuarioService.calcularNivelPorPuntos(saldo));
            usuarioRepository.save(usuario);
        }
        return usuarios;
    }
}
