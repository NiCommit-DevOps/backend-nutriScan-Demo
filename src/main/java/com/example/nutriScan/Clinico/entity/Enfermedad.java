package com.example.nutriScan.Clinico.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "enfermedad", schema = "public")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Enfermedad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idEnfermedad;

    @NotBlank(message = "El nombre de la enfermedad es requerido")
    @Column(name = "nombre", nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @NotBlank(message = "El nivel de riesgo es requerido")
    @Pattern(regexp = "Bajo|Medio|Alto", message = "El nivel de riesgo debe ser Bajo, Medio o Alto")
    @Column(name = "nivel_riesgo", length = 20)
    private String nivelRiesgo;
}
