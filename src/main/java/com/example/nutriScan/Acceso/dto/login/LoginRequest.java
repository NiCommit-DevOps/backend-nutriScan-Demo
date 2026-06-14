package com.example.nutriScan.Acceso.dto.login;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record LoginRequest(
        @NotBlank(message = "El usuario o correo es requerido")
        String identificador,

        @NotBlank(message = "La contraseña es requerida")
        String password) {
}
