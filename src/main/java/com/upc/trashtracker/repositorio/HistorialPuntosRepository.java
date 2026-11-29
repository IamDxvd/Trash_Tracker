package com.upc.trashtracker.repositorio;

import java.util.List;
import com.upc.trashtracker.entidades.HistorialPuntos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HistorialPuntosRepository extends JpaRepository<HistorialPuntos, Long> {

    List<HistorialPuntos> findByUsuarioIdUsuario(Long idUsuario);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select h from HistorialPuntos h where h.idHistorialPuntos = :id")
    java.util.Optional<HistorialPuntos> buscarParaActualizar(@org.springframework.data.repository.query.Param("id") Long id);
}
