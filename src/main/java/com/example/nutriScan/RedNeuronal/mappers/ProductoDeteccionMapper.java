package com.example.nutriScan.RedNeuronal.mappers;

import org.springframework.stereotype.Component;

import com.example.nutriScan.Producto.entity.Producto;
import com.example.nutriScan.RedNeuronal.dto.ProductoDetectadoDTO;

@Component
public class ProductoDeteccionMapper {

    public ProductoDetectadoDTO toDto(Producto producto) {
        if (producto == null) {
            return null;
        }

        return ProductoDetectadoDTO.builder()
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
                .build();
    }
}
