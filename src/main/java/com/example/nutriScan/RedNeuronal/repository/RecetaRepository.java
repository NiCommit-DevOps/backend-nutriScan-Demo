package com.example.nutriScan.RedNeuronal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.nutriScan.RedNeuronal.entity.Receta;

public interface RecetaRepository extends JpaRepository<Receta, Long> {

    @Query("""
            select distinct r from Receta r
            join RecetaProducto rp on rp.receta = r
            where rp.producto.idProducto = :idProducto
              and r.activo = true
            order by r.dificultad, r.idReceta
            """)
    List<Receta> listarActivasPorProducto(@Param("idProducto") Long idProducto);
}
