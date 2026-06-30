package com.example.nutriScan.Producto.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoListadoDTO {

    private Long idProducto;
    private String nombre;
    private String descripcion;
    private String porcion;

    private BigDecimal calorias;
    private BigDecimal grasas;
    private BigDecimal azucares;
    private BigDecimal sodio;
    private BigDecimal proteinas;
    private BigDecimal carbohidratos;

    private Boolean activo;

    private Long idCategoria;
    private String nombreCategoria;
}