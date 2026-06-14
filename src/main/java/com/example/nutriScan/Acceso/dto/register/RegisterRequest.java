package com.example.nutriScan.Acceso.dto.register;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record RegisterRequest(
        @NotBlank(message = "El nombre es requerido")
        @Size(max = 50, message = "El nombre no puede exceder los 50 caracteres")
        String nombre,

        @NotBlank(message = "El apellido es requerido")
        @Size(max = 50, message = "El apellido no puede exceder los 50 caracteres")
        String apellido,

        @NotBlank(message = "El correo es requerido")
        @Email(message = "El formato del correo no es válido")
        @Size(max = 150, message = "El correo no puede exceder los 150 caracteres")
        String correo,

        // Opcional: si no se envía, se usa el correo como username.
        @Size(max = 50, message = "El username no puede exceder los 50 caracteres")
        String username,

        @NotBlank(message = "La contraseña es requerida")
        @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
        String password,

        @Size(max = 20, message = "El teléfono no puede exceder los 20 caracteres")
        String telefono,

        @NotBlank(message = "El sexo es requerido")
        @Pattern(regexp = "[MFO]", message = "Sexo debe ser M, F u O")
        String sexo,

        // ---- Datos físicos iniciales (opcionales) ----
        Double peso,
        Double altura,
        LocalDate fechaNacimiento) {
}
