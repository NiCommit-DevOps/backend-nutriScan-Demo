package com.example.nutriScan.Producto.repository;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.nutriScan.Producto.entity.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {


    boolean existsByNombreIgnoreCase(String nombre);

    Optional<Producto> findFirstByNombreIgnoreCaseAndActivoTrue(String nombre);

    boolean existsByNombreIgnoreCaseAndIdProductoNot(
            String nombre,
            Long idProducto
    );


    Optional<Producto> findByIdProducto(Long idProducto);


    @Query("""
        SELECT p
        FROM Producto p
        WHERE (:nombre IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
          AND (:idCategoria IS NULL OR p.idCategoria = :idCategoria)
          AND (:activo IS NULL OR p.activo = :activo)
        ORDER BY p.idProducto DESC
    """)
    Page<Producto> listarFiltrado(
            @Param("nombre") String nombre,
            @Param("idCategoria") Long idCategoria,
            @Param("activo") Boolean activo,
            Pageable pageable
    );


    @Query("""
        SELECT p
        FROM Producto p
        WHERE p.activo = true
        ORDER BY p.nombre
    """)
    Page<Producto> listarActivos(Pageable pageable);

    @Query(value = """
    SELECT 
        p.id AS idProducto,
        p.nombre AS nombre,
        p.descripcion AS descripcion,
        p.porcion AS porcion,
        p.calorias AS calorias,
        p.grasas AS grasas,
        p.azucares AS azucares,
        p.sodio AS sodio,
        p.proteinas AS proteinas,
        p.carbohidratos AS carbohidratos,
        p.activo AS activo,
        c.id AS idCategoria,
        c.nombre AS nombreCategoria
    FROM producto p
    INNER JOIN categoria c ON c.id = p.idcategoria
    WHERE (:nombre IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
      AND (:idCategoria IS NULL OR p.idcategoria = :idCategoria)
      AND (:activo IS NULL OR p.activo = :activo)
    ORDER BY p.id DESC
    """,
    countQuery = """
    SELECT COUNT(*)
    FROM producto p
    INNER JOIN categoria c ON c.id = p.idcategoria
    WHERE (:nombre IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
      AND (:idCategoria IS NULL OR p.idcategoria = :idCategoria)
      AND (:activo IS NULL OR p.activo = :activo)
    """,
    nativeQuery = true)
Page<ProductoListadoProjection> listarProductosFiltrado(
        @Param("nombre") String nombre,
        @Param("idCategoria") Long idCategoria,
        @Param("activo") Boolean activo,
        Pageable pageable
);

public static interface ProductoListadoProjection {
    Long getIdProducto();
    String getNombre();
    String getDescripcion();
    String getPorcion();
    BigDecimal getCalorias();
    BigDecimal getGrasas();
    BigDecimal getAzucares();
    BigDecimal getSodio();
    BigDecimal getProteinas();
    BigDecimal getCarbohidratos();
    Boolean getActivo();
    Long getIdCategoria();
    String getNombreCategoria();
}

}
