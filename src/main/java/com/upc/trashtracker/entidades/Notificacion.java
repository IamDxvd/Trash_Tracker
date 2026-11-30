package com.upc.trashtracker.entidades;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "notificacion", uniqueConstraints = @UniqueConstraint(name = "uk_notificacion_evento_usuario_tipo", columnNames = {"evento_id", "usuario_id", "tipo"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_notificacion")
    private Long idNotificacion;

    @Column(name = "tipo")
    private String tipo;

    @Column(name = "contenido", length = 1000)
    private String contenido;

    @Column(name = "leido")
    private Boolean leido;

    @Column(name = "fecha")
    private LocalDateTime fecha;

    @Column(name = "evento_id")
    private Long eventoId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Usuario usuario;

}
