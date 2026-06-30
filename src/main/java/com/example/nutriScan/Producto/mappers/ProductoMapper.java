package com.example.nutriScan.Producto.mappers;

import com.example.nutriScan.Producto.dto.ProductoListadoDTO;
import com.example.nutriScan.Producto.dto.ProductoRequestDTO;
import com.example.nutriScan.Producto.dto.ProductoResponseDTO;
import com.example.nutriScan.Producto.entity.Producto;
import com.example.nutriScan.Producto.repository.ProductoRepository.ProductoListadoProjection;

public class ProductoMapper {

    public static Producto toEntity(ProductoRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        return Producto.builder()
                .nombre(limpiarTexto(dto.getNombre()))
                .descripcion(limpiarTexto(dto.getDescripcion()))
                .porcion(limpiarTexto(dto.getPorcion()))
                .calorias(dto.getCalorias())
                .grasas(dto.getGrasas())
                .azucares(dto.getAzucares())
                .sodio(dto.getSodio())
                .proteinas(dto.getProteinas())
                .carbohidratos(dto.getCarbohidratos())
                .idCategoria(dto.getIdCategoria())
                .activo(true)
                .build();
    }

    public static void actualizarEntity(Producto producto, ProductoRequestDTO dto) {
        if (producto == null || dto == null) {
            return;
        }

        producto.setNombre(limpiarTexto(dto.getNombre()));
        producto.setDescripcion(limpiarTexto(dto.getDescripcion()));
        producto.setPorcion(limpiarTexto(dto.getPorcion()));
        producto.setCalorias(dto.getCalorias());
        producto.setGrasas(dto.getGrasas());
        producto.setAzucares(dto.getAzucares());
        producto.setSodio(dto.getSodio());
        producto.setProteinas(dto.getProteinas());
        producto.setCarbohidratos(dto.getCarbohidratos());
        producto.setIdCategoria(dto.getIdCategoria());
    }

    public static ProductoResponseDTO toResponseDTO(Producto producto) {
        if (producto == null) {
            return null;
        }

        return ProductoResponseDTO.builder()
                .idProducto(producto.getIdProducto())
                .nombre(producto.getNombre())
                .descripcion(producto.getDescripcion())
                .porcion(producto.getPorcion())
                .calorias(producto.getCalorias())
                .grasas(producto.getGrasas())
                .azucares(producto.getAzucares())
                .sodio(producto.getSodio())
                .proteinas(producto.getProteinas())
                .carbohidratos(producto.getCarbohidratos())
                .activo(producto.getActivo())
                .idCategoria(producto.getIdCategoria())
                .build();
    }

    public static ProductoListadoDTO toListadoDTO(ProductoListadoProjection p) {
        if (p == null) {
            return null;
        }

        return ProductoListadoDTO.builder()
                .idProducto(p.getIdProducto())
                .nombre(p.getNombre())
                .descripcion(p.getDescripcion())
                .porcion(p.getPorcion())
                .calorias(p.getCalorias())
                .grasas(p.getGrasas())
                .azucares(p.getAzucares())
                .sodio(p.getSodio())
                .proteinas(p.getProteinas())
                .carbohidratos(p.getCarbohidratos())
                .activo(p.getActivo())
                .idCategoria(p.getIdCategoria())
                .nombreCategoria(p.getNombreCategoria())
                .build();
    }

    private static String limpiarTexto(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }
        return valor.trim();
    }
}