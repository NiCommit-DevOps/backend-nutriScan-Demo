package com.example.nutriScan.RedNeuronal.entity;

import java.math.BigDecimal;

import com.example.nutriScan.Producto.entity.Producto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(
        name = "receta_producto",
        schema = "public",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_receta_producto",
                columnNames = { "idreceta", "idproducto" }))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecetaProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idRecetaProducto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idreceta", nullable = false)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Receta receta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idproducto", nullable = false)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Producto producto;

    @Column(name = "cantidad", precision = 10, scale = 2)
    private BigDecimal cantidad;

    @Column(name = "unidad", length = 30)
    private String unidad;
}
