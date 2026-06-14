package com.example.nutriScan.Acceso.dto.login;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record SendCodeRequest(
        @NotBlank(message = "El correo es requerido")
        @Email(message = "El formato del correo no es válido")
        String correo) {
}
