package com.example.nutriScan.Acceso.dto.rol;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record AssignRole(
        @NotNull(message = "idRol es requerido") Long idRol) {
}
