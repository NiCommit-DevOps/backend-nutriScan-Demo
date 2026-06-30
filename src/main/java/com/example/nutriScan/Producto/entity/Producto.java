package com.example.nutriScan.Producto.entity;

import java.math.BigDecimal;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(name = "producto", schema = "public")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idProducto;

    @NotNull(message = "La categoría es obligatoria")
    @Column(name = "idcategoria", nullable = false)
    private Long idCategoria;

    @NotBlank(message = "El nombre del producto no puede estar vacío")
    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "descripcion", length = 255)
    private String descripcion;

    @NotBlank(message = "La porción no puede estar vacía")
    @Column(name = "porcion", nullable = false, length = 50)
    private String porcion;

    @NotNull
    @DecimalMin(value = "0.0", message = "Las calorías no pueden ser negativas")
    @Column(name = "calorias", nullable = false)
    private BigDecimal calorias;

    @NotNull
    @DecimalMin(value = "0.0", message = "Las grasas no pueden ser negativas")
    @Column(name = "grasas", nullable = false)
    private BigDecimal grasas;

    @NotNull
    @DecimalMin(value = "0.0", message = "Los azúcares no pueden ser negativos")
    @Column(name = "azucares", nullable = false)
    private BigDecimal azucares;

    @NotNull
    @DecimalMin(value = "0.0", message = "El sodio no puede ser negativo")
    @Column(name = "sodio", nullable = false)
    private BigDecimal sodio;

    @NotNull
    @DecimalMin(value = "0.0", message = "Las proteínas no pueden ser negativas")
    @Column(name = "proteinas", nullable = false)
    private BigDecimal proteinas;

    @NotNull
    @DecimalMin(value = "0.0", message = "Los carbohidratos no pueden ser negativos")
    @Column(name = "carbohidratos", nullable = false)
    private BigDecimal carbohidratos;

    @Builder.Default
    @Column(name = "activo", nullable = false)
    private Boolean activo = true;
}