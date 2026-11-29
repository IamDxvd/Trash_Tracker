package com.upc.trashtracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogroDTO {
    private String nombre;
    private String criterio;
    private com.upc.trashtracker.entidades.TipoCriterioLogro tipoCriterio;
    private Integer cantidadObjetivo;
}
