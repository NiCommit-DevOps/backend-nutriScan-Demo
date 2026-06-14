package com.example.nutriScan.Acceso.dto.rol;

import lombok.Builder;

@Builder
public record RolResponse(
        Long idRol,
        String nombre,
        String descripcion,
        Boolean activo) {
}
