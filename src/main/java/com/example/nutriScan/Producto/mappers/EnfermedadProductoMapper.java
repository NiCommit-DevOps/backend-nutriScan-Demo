package com.example.nutriScan.Producto.mappers;

import com.example.nutriScan.Producto.dto.EnfermedadProductoResponseDTO;
import com.example.nutriScan.Producto.entity.EnfermedadProducto;

public class EnfermedadProductoMapper {

    public static EnfermedadProductoResponseDTO toResponseDTO(EnfermedadProducto entity) {
        if (entity == null) {
            return null;
        }

        return EnfermedadProductoResponseDTO.builder()
                .idEnfermedadProducto(entity.getIdEnfermedadProducto())
                .idProducto(entity.getIdProducto())
                .idEnfermedad(entity.getIdEnfermedad())
                .nivelCompatibilidad(entity.getNivelCompatibilidad())
                .build();
    }
}