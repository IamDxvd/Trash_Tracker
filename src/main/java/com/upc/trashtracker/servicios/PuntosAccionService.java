package com.upc.trashtracker.servicios;

import com.upc.trashtracker.entidades.HistorialPuntos;
import com.upc.trashtracker.entidades.Reporte;
import com.upc.trashtracker.repositorio.HistorialPuntosRepository;
import com.upc.trashtracker.repositorio.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PuntosAccionService {
    private static final int PUNTOS_REPORTE_RESUELTO = 50;
    private final UsuarioRepository usuarios;
    private final HistorialPuntosRepository historial;
    private final UsuarioService usuarioService;
    private final jakarta.persistence.EntityManager entityManager;

    /** El llamador mantiene el bloqueo del reporte dentro de la misma transacción. */
    @Transactional(propagation = Propagation.MANDATORY)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void acreditarReporteResuelto(Reporte reporte) {
        if (!"LIMPIADO".equals(reporte.getEstado()) || Boolean.TRUE.equals(reporte.getPuntosAcreditados())) return;
        if (reporte.getUsuario() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El reporte no tiene autor para acreditar los puntos.");
        }
        var autor = usuarios.buscarParaActualizar(reporte.getUsuario().getIdUsuario())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Autor del reporte no encontrado."));
        entityManager.refresh(autor, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
        int saldo = Math.addExact(autor.getPuntosTotales() == null ? 0 : autor.getPuntosTotales(), PUNTOS_REPORTE_RESUELTO);
        autor.setPuntosTotales(saldo);
        autor.setNivel(usuarioService.calcularNivelPorPuntos(saldo));
        usuarios.save(autor);

        HistorialPuntos movimiento = new HistorialPuntos();
        movimiento.setUsuario(autor);
        movimiento.setCantidad(PUNTOS_REPORTE_RESUELTO);
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setMotivo("Reporte #" + reporte.getIdReporte() + " resuelto y validado por administración");
        historial.save(movimiento);
        reporte.setPuntosAcreditados(true);
    }
}
