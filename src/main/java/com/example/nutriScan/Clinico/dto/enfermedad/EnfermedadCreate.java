package com.example.nutriScan.Clinico.dto.enfermedad;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record EnfermedadCreate(
        @NotBlank(message = "El nombre es requerido")
        @Size(max = 100, message = "El nombre no puede exceder los 100 caracteres")
        String nombre,

        String descripcion,

        @NotBlank(message = "El nivel de riesgo es requerido")
        @Pattern(regexp = "Bajo|Medio|Alto", message = "El nivel de riesgo debe ser Bajo, Medio o Alto")
        String nivelRiesgo) {
}
