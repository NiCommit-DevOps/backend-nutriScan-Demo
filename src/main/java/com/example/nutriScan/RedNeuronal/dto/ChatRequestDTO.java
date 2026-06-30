package com.example.nutriScan.RedNeuronal.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChatRequestDTO {

    @NotNull(message = "La detección es obligatoria")
    private Long idDeteccion;

    @NotBlank(message = "El mensaje es obligatorio")
    @Size(max = 1000)
    private String mensaje;

    @Pattern(
            regexp = "FACIL|MEDIO|AVANZADO",
            message = "La dificultad debe ser FACIL, MEDIO o AVANZADO")
    private String dificultadUsada;

    private List<Long> recetasMostradas;
}
