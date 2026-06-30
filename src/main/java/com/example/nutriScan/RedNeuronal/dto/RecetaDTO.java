package com.example.nutriScan.RedNeuronal.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RecetaDTO {
    Long idReceta;
    String nombre;
    String descripcion;
    String instrucciones;
    Integer tiempoPreparacion;
    String dificultad;
    String valorNutricional;
    String imagenUrl;
}
