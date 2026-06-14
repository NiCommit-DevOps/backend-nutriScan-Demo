package com.example.nutriScan.Clinico.dto.enfermedad;

import lombok.Builder;

@Builder
public record EnfermedadResponse(
        Long idEnfermedad,
        String nombre,
        String descripcion,
        String nivelRiesgo) {
}
