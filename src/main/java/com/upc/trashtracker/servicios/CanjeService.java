package com.upc.trashtracker.servicios;

import com.upc.trashtracker.dto.CanjeRequestDTO;
import com.upc.trashtracker.dto.CanjeResponseDTO;
import com.upc.trashtracker.entidades.HistorialPuntos;
import com.upc.trashtracker.repositorio.HistorialPuntosRepository;
import com.upc.trashtracker.dto.CanjeDTO;
import com.upc.trashtracker.entidades.Canje;
import com.upc.trashtracker.entidades.Recompensa;
import com.upc.trashtracker.entidades.Usuario;
import com.upc.trashtracker.repositorio.CanjeRepository;
import com.upc.trashtracker.repositorio.RecompensaRepository;
import com.upc.trashtracker.repositorio.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class CanjeService {

    @Autowired
    private CanjeRepository canjeRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RecompensaRepository recompensaRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Transactional
    public Canje guardar(CanjeDTO canjeDTO) {
        if (canjeDTO.getUsuarioId() == null || canjeDTO.getRecompensaId() == null) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,
                    "El usuario y la recompensa son obligatorios para registrar un canje pendiente.");
        }
        if (esCompletado(canjeDTO.getEstado())) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,
                    "Los canjes completados deben originarse mediante la operación de canje, que descuenta saldo y registra el historial.");
        }
        Canje canje = new Canje();
        canje.setFecha(canjeDTO.getFecha() != null ? canjeDTO.getFecha() : LocalDateTime.now());
        canje.setEstado(canjeDTO.getEstado() != null ? canjeDTO.getEstado() : "PENDIENTE");

        if (canjeDTO.getUsuarioId() != null) {
            Usuario usuario = usuarioRepository.findById(canjeDTO.getUsuarioId())
                    .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Usuario no encontrado con ID: " + canjeDTO.getUsuarioId()));
            canje.setUsuario(usuario);
        }
        if (canjeDTO.getRecompensaId() != null) {
            Recompensa recompensa = recompensaRepository.findById(canjeDTO.getRecompensaId())
                    .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Recompensa no encontrada con ID: " + canjeDTO.getRecompensaId()));
            canje.setRecompensa(recompensa);
        }
        return canjeRepository.save(canje);
    }

    public List<Canje> listarTodos() {
        return canjeRepository.findAll();
    }

    public Optional<Canje> buscarPorId(Long id) {
        return canjeRepository.findById(id);
    }

    @Transactional
    public Canje actualizar(Long id, CanjeDTO canjeDTO) {
        Canje existente = canjeRepository.buscarParaActualizar(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Canje no encontrado con ID: " + id));
        boolean completado = esCompletado(existente.getEstado());
        if (canjeDTO.getEstado() != null && esCompletado(canjeDTO.getEstado()) != completado) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,
                    "El estado de un canje no puede cambiar a o desde COMPLETADO por esta ruta.");
        }
        if (completado && ((canjeDTO.getUsuarioId() != null && (existente.getUsuario() == null
                || !canjeDTO.getUsuarioId().equals(existente.getUsuario().getIdUsuario())))
                || (canjeDTO.getRecompensaId() != null && (existente.getRecompensa() == null
                || !canjeDTO.getRecompensaId().equals(existente.getRecompensa().getIdRecompensa()))))) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,
                    "No se puede cambiar el usuario o la recompensa de un canje completado.");
        }
        if (canjeDTO.getFecha() != null) existente.setFecha(canjeDTO.getFecha());
        if (canjeDTO.getEstado() != null) existente.setEstado(canjeDTO.getEstado());
        if (canjeDTO.getUsuarioId() != null) {
            Usuario usuario = usuarioRepository.findById(canjeDTO.getUsuarioId())
                    .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Usuario no encontrado con ID: " + canjeDTO.getUsuarioId()));
            existente.setUsuario(usuario);
        }
        if (canjeDTO.getRecompensaId() != null) {
            Recompensa recompensa = recompensaRepository.findById(canjeDTO.getRecompensaId())
                    .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Recompensa no encontrada con ID: " + canjeDTO.getRecompensaId()));
            existente.setRecompensa(recompensa);
        }
        return canjeRepository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        Canje canje = canjeRepository.buscarParaActualizar(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Canje no encontrado con ID: " + id));
        if (esCompletado(canje.getEstado())) {
            revertirCanjeCompletado(canje);
        }
        canjeRepository.delete(canje);
    }

    private void revertirCanjeCompletado(Canje canje) {
        if (canje.getUsuario() == null || canje.getRecompensa() == null
                || canje.getPuntosConsumidos() == null || canje.getPuntosConsumidos() <= 0) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,
                    "No se puede revertir este canje antiguo con seguridad; no tiene registrado su costo original.");
        }
        Usuario usuario = usuarioRepository.buscarParaActualizar(canje.getUsuario().getIdUsuario())
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Usuario del canje no encontrado."));
        Recompensa recompensa = recompensaRepository.buscarParaActualizar(canje.getRecompensa().getIdRecompensa())
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Recompensa del canje no encontrada."));

        int costo = canje.getPuntosConsumidos();
        int saldo = Math.addExact(usuario.getPuntosTotales() == null ? 0 : usuario.getPuntosTotales(), costo);
        usuario.setPuntosTotales(saldo);
        usuario.setNivel(usuarioService.calcularNivelPorPuntos(saldo));
        recompensa.setStock(Math.addExact(recompensa.getStock() == null ? 0 : recompensa.getStock(), 1));
        usuarioRepository.save(usuario);
        recompensaRepository.save(recompensa);

        HistorialPuntos reverso = new HistorialPuntos();
        reverso.setUsuario(usuario);
        reverso.setCantidad(costo);
        reverso.setFecha(LocalDateTime.now());
        reverso.setMotivo("Reembolso por eliminación del canje #" + canje.getIdCanje());
        historialPuntosRepository.save(reverso);
    }

    private boolean esCompletado(String estado) {
        return estado != null && "COMPLETADO".equalsIgnoreCase(estado.trim());
    }

    // Funciones adicionales integradas del backend unificado.
    @Autowired
    private HistorialPuntosRepository historialPuntosRepository;

    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("@accesoIntegracion.esPropietario(#request.idUsuario)")
    public CanjeResponseDTO realizarCanje(CanjeRequestDTO request) {
        // 1. Validar Usuario
        Usuario usuario = usuarioRepository.buscarParaActualizar(request.getIdUsuario())
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Usuario no encontrado con ID: " + request.getIdUsuario()));

        // 2. Validar Recompensa
        Recompensa recompensa = recompensaRepository.buscarParaActualizar(request.getIdRecompensa())
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Recompensa no encontrada con ID: " + request.getIdRecompensa()));

        if (recompensa.getCostoPuntos() == null || recompensa.getCostoPuntos() <= 0) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, "Costo de recompensa invalido");
        }
        // 3. Validar Stock
        if (recompensa.getStock() == null || recompensa.getStock() <= 0) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, "La recompensa seleccionada no cuenta con stock disponible");
        }

        // 4. Validar Puntos del Usuario
        int puntosActuales = usuario.getPuntosTotales() != null ? usuario.getPuntosTotales() : 0;
        if (puntosActuales < recompensa.getCostoPuntos()) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, "Puntos insuficientes para canjear esta recompensa");
        }

        // 5. Actualizar Puntos y Stock
        usuario.setPuntosTotales(puntosActuales - recompensa.getCostoPuntos());
        usuario.setNivel(usuarioService.calcularNivelPorPuntos(usuario.getPuntosTotales()));
        recompensa.setStock(recompensa.getStock() - 1);

        usuarioRepository.save(usuario);
        recompensaRepository.save(recompensa);

        // 6. Registrar la transacción de Canje
        Canje canje = new Canje();
        canje.setFecha(LocalDateTime.now());
        canje.setEstado("COMPLETADO");
        canje.setUsuario(usuario);
        canje.setRecompensa(recompensa);
        canje.setPuntosConsumidos(recompensa.getCostoPuntos());
        canje = canjeRepository.save(canje);

        // 7. Registrar el movimiento negativo en HistorialPuntos
        HistorialPuntos historial = new HistorialPuntos();
        historial.setCantidad(-recompensa.getCostoPuntos());
        historial.setMotivo("Canje de Recompensa: " + recompensa.getNombre());
        historial.setFecha(LocalDateTime.now());
        historial.setUsuario(usuario);
        historialPuntosRepository.save(historial);

        // 8. Construir Respuesta DTO
        CanjeResponseDTO response = new CanjeResponseDTO();
        response.setIdCanje(canje.getIdCanje());
        response.setNombreRecompensa(recompensa.getNombre());
        response.setPuntosConsumidos(canje.getPuntosConsumidos());
        response.setPuntosRestantesUsuario(usuario.getPuntosTotales());
        response.setEstado(canje.getEstado());
        response.setFecha(canje.getFecha());

        return response;
    }
}
