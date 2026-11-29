package com.upc.trashtracker.repositorio;

import java.util.List;
import com.upc.trashtracker.entidades.Reporte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReporteRepository extends JpaRepository<Reporte, Long> {
    long countByUsuarioIdUsuario(Long usuarioId);
    long countByUsuarioIdUsuarioAndEstado(Long usuarioId, String estado);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select r from Reporte r where r.idReporte = :id")
    java.util.Optional<Reporte> buscarParaActualizar(@org.springframework.data.repository.query.Param("id") Long id);

    List<Reporte> findByTipoResiduoNombre(String nombre);
    List<Reporte> findByDescripcionContainingIgnoreCase(String texto);
    List<Reporte> findByUsuarioIdUsuarioOrderByFechaHoraDesc(Long idUsuario);
    boolean existsByTipoResiduoIdTipoResiduo(Long idTipoResiduo);
}
