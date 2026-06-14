package com.example.nutriScan.Acceso.dto.login;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;

@Builder
public record VerifyCodeRequest(
        @NotBlank(message = "El correo es requerido")
        @Email(message = "El formato del correo no es válido")
        String correo,

        @NotBlank(message = "El código es requerido")
        @Pattern(regexp = "\\d{6}", message = "El código debe tener 6 dígitos")
        String codigo) {
}
