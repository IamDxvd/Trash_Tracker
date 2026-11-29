package com.upc.trashtracker.entidades;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "logro")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Logro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_logro")
    private Long idLogro;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "criterio")
    private String criterio;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_criterio")
    private TipoCriterioLogro tipoCriterio;

    @Column(name = "cantidad_objetivo")
    private Integer cantidadObjetivo;

    @OneToMany(mappedBy = "logro", cascade = CascadeType.ALL, orphanRemoval = true)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private List<LogroUsuario> logrosUsuario = new ArrayList<>();

}
