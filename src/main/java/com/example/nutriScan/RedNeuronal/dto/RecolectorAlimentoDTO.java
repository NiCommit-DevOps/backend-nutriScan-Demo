package com.example.nutriScan.RedNeuronal.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RecolectorAlimentoDTO {
    Long idDeteccion;
    String alimentoDetectado;
    BigDecimal confianza;
    ProductoDetectadoDTO producto;
    List<RecetaDTO> recetas;
    List<CompatibilidadSaludDTO> compatibilidades;
    String mensajeInicial;
}
