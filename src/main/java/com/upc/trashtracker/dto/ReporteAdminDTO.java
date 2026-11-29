package com.upc.trashtracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Datos que un administrador puede crear o editar de un reporte (sin foto). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReporteAdminDTO {
    private Long usuarioId;
    private Long tipoResiduoId;
    @Size(max = 1000, message = "La descripción no puede superar los 1000 caracteres.")
    private String descripcion;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private String estado;
}
