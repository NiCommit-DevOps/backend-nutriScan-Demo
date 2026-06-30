package com.example.nutriScan.RedNeuronal.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class HistorialDeteccionDTO {
    Long idDeteccion;
    Long idProducto;
    String producto;
    String etiquetaDetectada;
    BigDecimal confianza;
    String rutaImagen;
    LocalDateTime fecha;
}
