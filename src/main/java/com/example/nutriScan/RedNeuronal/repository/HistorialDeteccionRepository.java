package com.example.nutriScan.RedNeuronal.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.nutriScan.RedNeuronal.entity.HistorialDeteccion;

public interface HistorialDeteccionRepository extends JpaRepository<HistorialDeteccion, Long> {

    @Query("""
            select h from HistorialDeteccion h
            join fetch h.producto
            where h.cliente.usuario.idUsuario = :idUsuario
            order by h.fecha desc
            """)
    List<HistorialDeteccion> listarPorUsuario(@Param("idUsuario") Long idUsuario);

    @Query("""
            select h from HistorialDeteccion h
            join fetch h.producto
            join fetch h.cliente c
            join fetch c.usuario
            where h.idHistorialDeteccion = :idDeteccion
              and c.usuario.idUsuario = :idUsuario
            """)
    Optional<HistorialDeteccion> buscarDelUsuario(
            @Param("idDeteccion") Long idDeteccion,
            @Param("idUsuario") Long idUsuario);
}
