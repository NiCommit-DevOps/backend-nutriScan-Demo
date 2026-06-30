package com.example.nutriScan.Producto.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EnfermedadProductoRequestDTO {
    @NotNull
    private Long idProducto;

    @NotNull
    private Long idEnfermedad;

    @NotBlank
    private String nivelCompatibilidad;
}