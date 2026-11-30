package com.upc.trashtracker.entidades;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "asistencia_evento")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AsistenciaEvento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asistencia_evento")
    private Long idAsistenciaEvento;

    @Column(name = "confirmado")
    private Boolean confirmado;

    @Column(name = "asistio")
    private Boolean asistio;

    @Column(name = "fecha_validacion")
    private java.time.LocalDateTime fechaValidacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evento_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Evento evento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Usuario usuario;

}
