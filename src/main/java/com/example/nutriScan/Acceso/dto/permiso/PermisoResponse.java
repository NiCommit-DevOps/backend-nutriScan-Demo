package com.example.nutriScan.Acceso.dto.permiso;

import lombok.Builder;

@Builder
public record PermisoResponse(
        Long idPermiso,
        String nombre,
        String descripcion) {
}
