package com.upc.trashtracker.repositorio;

import com.upc.trashtracker.entidades.Canje;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CanjeRepository extends JpaRepository<Canje, Long> {
    java.util.List<Canje> findByUsuarioIdUsuario(Long idUsuario);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select c from Canje c where c.idCanje = :id")
    java.util.Optional<Canje> buscarParaActualizar(@org.springframework.data.repository.query.Param("id") Long id);
}
