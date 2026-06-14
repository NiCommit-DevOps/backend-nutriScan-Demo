package com.example.nutriScan.Acceso.dto.perfil;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record CambioPasswordRequest(
        @NotBlank(message = "La contraseña actual es requerida")
        String passwordActual,

        @NotBlank(message = "La nueva contraseña es requerida")
        @Size(min = 8, message = "La nueva contraseña debe tener al menos 8 caracteres")
        String passwordNueva,

        @NotBlank(message = "La confirmación de la contraseña es requerida")
        String confirmarPassword) {
}
