package com.example.nutriScan.Acceso.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.nutriScan.Acceso.entity.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByCorreo(String correo);

    boolean existsByUsername(String username);

    Optional<Usuario> findByCorreo(String correo);

    Optional<Usuario> findByUsername(String username);

    /**
     * Carga un usuario activo con su rol y los permisos de ese rol en un solo
     * fetch (login por username o correo), para construir el principal de
     * seguridad sin N+1 queries.
     */
    @Query("""
            select u from Usuario u
            left join fetch u.rol r
            left join fetch r.rolesPermiso rp
            left join fetch rp.permiso
            where (u.username = :identificador or u.correo = :identificador)
              and u.activo = true
            """)
    Optional<Usuario> findActiveByUsernameOrCorreoWithAuthorities(@Param("identificador") String identificador);

    /**
     * Carga un usuario por ID con su rol y permisos en un solo fetch.
     */
    @Query("""
            select u from Usuario u
            left join fetch u.rol r
            left join fetch r.rolesPermiso rp
            left join fetch rp.permiso
            where u.idUsuario = :id
            """)
    Optional<Usuario> findByIdWithRol(@Param("id") Long id);

    /**
     * Carga todos los usuarios con su rol (y permisos) en un solo fetch.
     */
    @Query("""
            select distinct u from Usuario u
            left join fetch u.rol r
            left join fetch r.rolesPermiso rp
            left join fetch rp.permiso
            """)
    List<Usuario> findAllWithRol();
}
