package com.example.nutriScan.RedNeuronal.dto;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ProductoDetectadoDTO {
    Long idProducto;
    String nombre;
    String descripcion;
    String porcion;
    BigDecimal calorias;
    BigDecimal grasas;
    BigDecimal azucares;
    BigDecimal sodio;
    BigDecimal proteinas;
    BigDecimal carbohidratos;
}
