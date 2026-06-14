package com.example.nutriScan.Acceso.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.nutriScan.Acceso.entity.RolPermiso;

@Repository
public interface RolPermisoRepository extends JpaRepository<RolPermiso, Long> {

    List<RolPermiso> findByRolIdRol(Long idRol);

    Optional<RolPermiso> findByRolIdRolAndPermisoIdPermiso(Long idRol, Long idPermiso);

    boolean existsByRolIdRolAndPermisoIdPermiso(Long idRol, Long idPermiso);

    void deleteByRolIdRol(Long idRol);

    void deleteByRolIdRolAndPermisoIdPermiso(Long idRol, Long idPermiso);
}
