package com.example.nutriScan.Clinico.dto.historial;

import java.time.LocalDate;

import lombok.Builder;

/**
 * Ítem del checklist de historial clínico (CU05): una enfermedad del catálogo
 * más la información de si el cliente la padece y su detalle de diagnóstico.
 */
@Builder
public record HistorialClinicoItem(
        Long idEnfermedad,
        String nombre,
        String descripcion,
        String nivelRiesgo,
        boolean padece,
        Long idClienteEnfermedad,
        LocalDate fechaDiagnostico,
        String observaciones) {
}
