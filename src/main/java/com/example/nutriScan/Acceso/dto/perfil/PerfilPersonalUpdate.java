package com.example.nutriScan.Acceso.dto.perfil;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record PerfilPersonalUpdate(
        @Size(max = 50, message = "El nombre no puede exceder los 50 caracteres")
        String nombre,

        @Size(max = 50, message = "El apellido no puede exceder los 50 caracteres")
        String apellido,

        @Size(max = 20, message = "El teléfono no puede exceder los 20 caracteres")
        String telefono,

        @Pattern(regexp = "[MFO]", message = "Sexo debe ser M, F u O")
        String sexo,

        Double peso,
        Double altura,
        LocalDateTime fechaNacimiento,

        @Size(max = 5, message = "El tipo de sangre no puede exceder los 5 caracteres")
        String tipoSangre,

        @Size(max = 255, message = "La foto de perfil no puede exceder los 255 caracteres")
        String fotoPerfil) {
}
