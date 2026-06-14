package com.example.nutriScan.Acceso.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.nutriScan.Acceso.entity.CodigoVerificacion;

@Repository
public interface CodigoVerificacionRepository extends JpaRepository<CodigoVerificacion, Long> {

    /** Último código no usado para un correo (el más reciente). */
    Optional<CodigoVerificacion> findTopByCorreoAndUsadoFalseOrderByIdCodigoDesc(String correo);

    Optional<CodigoVerificacion> findByCorreoAndCodigoAndUsadoFalse(String correo, String codigo);

    /** Invalida los códigos pendientes de un correo antes de emitir uno nuevo. */
    @Modifying
    @Query("update CodigoVerificacion c set c.usado = true where c.correo = :correo and c.usado = false")
    void invalidarPendientes(@Param("correo") String correo);
}
