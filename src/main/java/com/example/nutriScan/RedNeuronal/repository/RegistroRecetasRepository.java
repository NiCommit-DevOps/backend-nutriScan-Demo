package com.example.nutriScan.RedNeuronal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.nutriScan.RedNeuronal.dto.RegistroRecetasDTO;
import com.example.nutriScan.RedNeuronal.entity.RegistroRecetas;

public interface RegistroRecetasRepository extends JpaRepository<RegistroRecetas, Long> {

    @Query("""
        SELECT new com.example.nutriScan.RedNeuronal.dto.RegistroRecetasDTO(
            rr.idRegistroReceta,
            r.nombre,
            rr.imagenUrl,
            rr.receta,
            rr.fecha
        )
        FROM RegistroRecetas rr
        JOIN Receta r
            ON r.idReceta = rr.idReceta
        WHERE rr.idCliente = :idCliente
        ORDER BY rr.fecha DESC
    """)
    List<RegistroRecetasDTO> listarPorCliente(
            @Param("idCliente") Long idCliente);
}