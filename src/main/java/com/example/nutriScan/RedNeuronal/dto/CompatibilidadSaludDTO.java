package com.example.nutriScan.RedNeuronal.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CompatibilidadSaludDTO {
    Long idEnfermedad;
    String enfermedad;
    String nivelCompatibilidad;
}
