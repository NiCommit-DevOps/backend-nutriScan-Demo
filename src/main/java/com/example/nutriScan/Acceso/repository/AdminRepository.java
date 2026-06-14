package com.example.nutriScan.Acceso.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.nutriScan.Acceso.entity.Admin;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {

    Optional<Admin> findByUsuarioIdUsuario(Long idUsuario);

    boolean existsByUsuarioIdUsuario(Long idUsuario);

    /**
     * Carga un admin junto con su usuario (y el rol del usuario) en un solo fetch.
     */
    @Query("""
            select a from Admin a
            left join fetch a.usuario u
            left join fetch u.rol
            where a.idAdmin = :id
            """)
    Optional<Admin> findByIdWithUsuario(@Param("id") Long id);
}
