package com.example.nutriScan.Producto.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnfermedadProductoResponseDTO {
    private Long idEnfermedadProducto;
    private Long idProducto;
    private Long idEnfermedad;
    private String nivelCompatibilidad;
}