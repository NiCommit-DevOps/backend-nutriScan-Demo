package com.example.nutriScan.Producto.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "enfermedad_producto",
    schema = "public",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"id_enfermedad", "id_producto"})
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnfermedadProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idEnfermedadProducto;

    @NotNull(message = "La enfermedad es obligatoria")
    @Column(name = "id_enfermedad", nullable = false)
    private Long idEnfermedad;

    @NotNull(message = "El producto es obligatorio")
    @Column(name = "id_producto", nullable = false)
    private Long idProducto;

    @NotBlank(message = "El nivel de compatibilidad es obligatorio")
    @Pattern(
        regexp = "RECOMENDADO|RIESGOSO|NO_APTO",
        message = "El nivel debe ser RECOMENDADO, RIESGOSO o NO_APTO"
    )
    @Column(name = "nivel_compatibilidad", nullable = false, length = 20)
    private String nivelCompatibilidad;
}