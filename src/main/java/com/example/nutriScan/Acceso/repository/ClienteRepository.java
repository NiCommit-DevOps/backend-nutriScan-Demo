package com.example.nutriScan.Acceso.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.nutriScan.Acceso.entity.Cliente;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByUsuarioIdUsuario(Long idUsuario);

    boolean existsByUsuarioIdUsuario(Long idUsuario);

    /**
     * Carga un cliente junto con su usuario (y el rol del usuario) en un solo fetch.
     */
    @Query("""
            select c from Cliente c
            left join fetch c.usuario u
            left join fetch u.rol
            where c.idCliente = :id
            """)
    Optional<Cliente> findByIdWithUsuario(@Param("id") Long id);
}
