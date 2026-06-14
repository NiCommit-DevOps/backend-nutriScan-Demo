package com.example.nutriScan.Acceso.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.nutriScan.Acceso.entity.RefreshToken;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    @Modifying
    @Query("update RefreshToken rt set rt.revocado = true where rt.usuario.idUsuario = :idUsuario and rt.revocado = false")
    void revocarTodosPorUsuario(@Param("idUsuario") Long idUsuario);

    @Modifying
    @Query("delete from RefreshToken rt where rt.fechaExpiracion < CURRENT_TIMESTAMP")
    void eliminarExpirados();
}
