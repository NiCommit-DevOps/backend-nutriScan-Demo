package com.example.nutriScan.Producto.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductoRequestDTO {

    @NotBlank(message = "El nombre del producto es obligatorio")
    private String nombre;

    private String descripcion;

    @NotBlank(message = "La porción es obligatoria")
    private String porcion;

    @NotNull(message = "Las calorías son obligatorias")
    @DecimalMin(value = "0.0", message = "Las calorías no pueden ser negativas")
    private BigDecimal calorias;

    @NotNull(message = "Las grasas son obligatorias")
    @DecimalMin(value = "0.0", message = "Las grasas no pueden ser negativas")
    private BigDecimal grasas;

    @NotNull(message = "Los azúcares son obligatorios")
    @DecimalMin(value = "0.0", message = "Los azúcares no pueden ser negativos")
    private BigDecimal azucares;

    @NotNull(message = "El sodio es obligatorio")
    @DecimalMin(value = "0.0", message = "El sodio no puede ser negativo")
    private BigDecimal sodio;

    @NotNull(message = "Las proteínas son obligatorias")
    @DecimalMin(value = "0.0", message = "Las proteínas no pueden ser negativas")
    private BigDecimal proteinas;

    @NotNull(message = "Los carbohidratos son obligatorios")
    @DecimalMin(value = "0.0", message = "Los carbohidratos no pueden ser negativos")
    private BigDecimal carbohidratos;

    @NotNull(message = "La categoría es obligatoria")
    private Long idCategoria;
}