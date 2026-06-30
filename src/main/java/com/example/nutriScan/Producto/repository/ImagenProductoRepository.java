package com.example.nutriScan.Producto.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.nutriScan.Producto.entity.ImagenProducto;

public interface ImagenProductoRepository extends JpaRepository<ImagenProducto, Long> {

    List<ImagenProducto> findByIdProductoOrderByFechaCargaDesc(Long idProducto);

    Optional<ImagenProducto> findFirstByEtiquetaIaIgnoreCaseOrderByFechaCargaDesc(
            String etiquetaIa);

    boolean existsByIdProductoAndEtiquetaIaIgnoreCase(
            Long idProducto,
            String etiquetaIa);
}
