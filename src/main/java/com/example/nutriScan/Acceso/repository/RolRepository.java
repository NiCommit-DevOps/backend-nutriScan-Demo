package com.example.nutriScan.Acceso.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.nutriScan.Acceso.entity.Rol;

@Repository
public interface RolRepository extends JpaRepository<Rol, Long> {

    boolean existsByNombre(String nombre);

    Optional<Rol> findByNombre(String nombre);

    List<Rol> findByActivoTrue();

    /**
     * Carga un rol con sus permisos en un solo fetch.
     */
    @Query("""
            select r from Rol r
            left join fetch r.rolesPermiso rp
            left join fetch rp.permiso
            where r.idRol = :id
            """)
    Optional<Rol> findByIdWithPermisos(@Param("id") Long id);

    /**
     * Carga todos los roles con sus permisos en un solo fetch.
     */
    @Query("""
            select distinct r from Rol r
            left join fetch r.rolesPermiso rp
            left join fetch rp.permiso
            """)
    List<Rol> findAllWithPermisos();
}
