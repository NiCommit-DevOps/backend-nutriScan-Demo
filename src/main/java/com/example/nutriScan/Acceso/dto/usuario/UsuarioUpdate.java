package com.example.nutriScan.Acceso.dto.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record UsuarioUpdate(
        @Size(max = 50, message = "El nombre no puede exceder los 50 caracteres")
        String nombre,

        @Size(max = 50, message = "El apellido no puede exceder los 50 caracteres")
        String apellido,

        @Email(message = "El formato del correo no es válido")
        @Size(max = 150, message = "El correo no puede exceder los 150 caracteres")
        String correo,

        @Size(max = 20, message = "El teléfono no puede exceder los 20 caracteres")
        String telefono,

        @Pattern(regexp = "[MFO]", message = "Sexo debe ser M, F u O")
        String sexo,

        Long idRol,

        Boolean activo) {
}
