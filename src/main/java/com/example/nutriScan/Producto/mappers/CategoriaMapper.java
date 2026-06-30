package com.example.nutriScan.Producto.mappers;

import com.example.nutriScan.Producto.dto.CategoriaRequestDTO;
import com.example.nutriScan.Producto.dto.CategoriaResponseDTO;
import com.example.nutriScan.Producto.entity.Categoria;

public class CategoriaMapper {

    public static Categoria toEntity(CategoriaRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        return Categoria.builder()
                .nombre(limpiarTexto(dto.getNombre()))
                .descripcion(limpiarTexto(dto.getDescripcion()))
                .activo(true)
                .build();
    }

    public static void actualizarEntity(Categoria categoria, CategoriaRequestDTO dto) {
        if (categoria == null || dto == null) {
            return;
        }

        categoria.setNombre(limpiarTexto(dto.getNombre()));
        categoria.setDescripcion(limpiarTexto(dto.getDescripcion()));
    }

    public static CategoriaResponseDTO toResponseDTO(Categoria categoria) {
        if (categoria == null) {
            return null;
        }

        return CategoriaResponseDTO.builder()
                .idCategoria(categoria.getIdCategoria())
                .nombre(categoria.getNombre())
                .descripcion(categoria.getDescripcion())
                .activo(categoria.getActivo())
                .build();
    }

    private static String limpiarTexto(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }
        return valor.trim();
    }
}