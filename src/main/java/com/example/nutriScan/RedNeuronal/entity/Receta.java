package com.example.nutriScan.RedNeuronal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "receta", schema = "public")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Receta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idReceta;

    @NotBlank
    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @NotBlank
    @Column(name = "instrucciones", nullable = false, columnDefinition = "TEXT")
    private String instrucciones;

    @Column(name = "tiempo_preparacion")
    private Integer tiempoPreparacion;

    @NotBlank
    @Pattern(regexp = "FACIL|MEDIO|AVANZADO")
    @Column(name = "dificultad", nullable = false, length = 20)
    private String dificultad;

    @Column(name = "imagen_url", length = 255)
    private String imagenUrl;

    @Column(name = "valor_nutricional", columnDefinition = "TEXT")
    private String valorNutricional;

    @Builder.Default
    @Column(name = "activo", nullable = false)
    private Boolean activo = true;
}
