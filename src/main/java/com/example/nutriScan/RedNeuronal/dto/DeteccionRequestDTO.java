package com.example.nutriScan.RedNeuronal.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeteccionRequestDTO {

    @NotBlank(message = "La etiqueta detectada es obligatoria")
    @Size(max = 150)
    private String alimento;

    @NotNull(message = "La confianza es obligatoria")
    @DecimalMin(value = "60.0", message = "La confianza mínima aceptada es 60")
    @DecimalMax(value = "100.0", message = "La confianza no puede superar 100")
    private BigDecimal confianza;
}
