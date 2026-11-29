package com.upc.trashtracker.entidades;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tipo_residuo")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TipoResiduo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_residuo")
    private Long idTipoResiduo;

    @Column(name = "nombre")
    private String nombre;

    @OneToMany(mappedBy = "tipoResiduo")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private List<Reporte> reportes = new ArrayList<>();

}
