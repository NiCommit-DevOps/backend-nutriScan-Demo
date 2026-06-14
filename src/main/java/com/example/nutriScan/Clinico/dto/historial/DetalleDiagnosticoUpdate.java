package com.example.nutriScan.Clinico.dto.historial;

import java.time.LocalDate;

import lombok.Builder;

@Builder
public record DetalleDiagnosticoUpdate(
        LocalDate fechaDiagnostico,
        String observaciones) {
}
