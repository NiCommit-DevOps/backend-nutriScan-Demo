package com.example.nutriScan.Producto.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.nutriScan.Producto.entity.EnfermedadProducto;

@Repository
public interface EnfermedadProductoRepository extends JpaRepository<EnfermedadProducto, Long> {

    @Query(value = """
        SELECT *
        FROM enfermedad_producto
        WHERE id_producto = :idProducto
        ORDER BY id ASC
        """, nativeQuery = true)
    List<EnfermedadProducto> listarPorProducto(@Param("idProducto") Long idProducto);

    @Query(value = """
        SELECT *
        FROM enfermedad_producto
        WHERE id_enfermedad = :idEnfermedad
        ORDER BY id ASC
        """, nativeQuery = true)
    List<EnfermedadProducto> listarPorEnfermedad(@Param("idEnfermedad") Long idEnfermedad);

    @Query(value = """
        SELECT *
        FROM enfermedad_producto
        WHERE id_producto = :idProducto
          AND id_enfermedad = :idEnfermedad
        LIMIT 1
        """, nativeQuery = true)
    Optional<EnfermedadProducto> buscarRelacion(
            @Param("idProducto") Long idProducto,
            @Param("idEnfermedad") Long idEnfermedad
    );

    @Query(value = """
        SELECT EXISTS (
            SELECT 1
            FROM enfermedad_producto
            WHERE id_producto = :idProducto
              AND id_enfermedad = :idEnfermedad
        )
        """, nativeQuery = true)
    boolean existeRelacion(
            @Param("idProducto") Long idProducto,
            @Param("idEnfermedad") Long idEnfermedad
    );
}