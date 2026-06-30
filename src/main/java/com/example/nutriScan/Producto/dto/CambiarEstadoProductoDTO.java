package com.example.nutriScan.Producto.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CambiarEstadoProductoDTO {

    @NotNull(message = "El estado activo es obligatorio")
    private Boolean activo;
}