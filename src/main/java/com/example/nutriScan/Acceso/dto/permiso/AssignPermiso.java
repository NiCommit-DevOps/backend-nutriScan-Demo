package com.example.nutriScan.Acceso.dto.permiso;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record AssignPermiso(
    @NotNull(message = "idPermiso es requerido") Long idPermiso) {
}
