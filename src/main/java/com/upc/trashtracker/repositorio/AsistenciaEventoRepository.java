package com.upc.trashtracker.repositorio;

import java.util.List;
import java.util.Optional;
import com.upc.trashtracker.entidades.AsistenciaEvento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AsistenciaEventoRepository extends JpaRepository<AsistenciaEvento, Long> {

    @org.springframework.data.jpa.repository.Query("select count(distinct a.evento.idEvento) from AsistenciaEvento a where a.usuario.idUsuario = :usuarioId and a.asistio = true and a.fechaValidacion is not null and a.evento.fecha < :hoy")
    long contarAsistenciasReales(@org.springframework.data.repository.query.Param("usuarioId") Long usuarioId,
                                @org.springframework.data.repository.query.Param("hoy") java.time.LocalDate hoy);

    Optional<AsistenciaEvento> findByEventoIdEventoAndUsuarioIdUsuario(Long idEvento, Long idUsuario);
    List<AsistenciaEvento> findByEventoIdEvento(Long idEvento);
    List<AsistenciaEvento> findByUsuarioIdUsuario(Long idUsuario);
}
