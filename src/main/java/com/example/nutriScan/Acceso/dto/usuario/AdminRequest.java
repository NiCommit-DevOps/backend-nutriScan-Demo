package com.example.nutriScan.Acceso.dto.usuario;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record AdminRequest(
        // Datos del usuario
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

        @NotBlank(message = "El username es requerido")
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

        @NotNull(message = "El rol es requerido")
        Long idRol,

        // Datos propios del admin
        @Size(max = 50, message = "El cargo no puede exceder los 50 caracteres")
        String cargo,

        LocalDateTime fechaIngreso,

        @Size(max = 100, message = "La especialidad no puede exceder los 100 caracteres")
        String especialidad) {
}
