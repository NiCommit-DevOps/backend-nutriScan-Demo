package com.example.nutriScan.RedNeuronal.dto;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RegistroRecetasDTO {

    Long idRegistroReceta;
    String nombreReceta;
    String imagenUrl;
        String receta;
    LocalDateTime fecha;

}