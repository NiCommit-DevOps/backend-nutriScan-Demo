package com.example.nutriScan.RedNeuronal.dto;

import java.util.List;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RespuestaIaDTO {
    String mensajeIa;
    String dificultadUsada;
    Boolean charlaFinalizada;
    RecetaDTO receta;
    private List<Long> recetasMostradas;
}
