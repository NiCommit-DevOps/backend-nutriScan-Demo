package com.example.nutriScan.Acceso.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.nutriScan.Acceso.entity.Permiso;

@Repository
public interface PermisoRepository extends JpaRepository<Permiso, Long> {

    boolean existsByNombre(String nombre);

    Optional<Permiso> findByNombre(String nombre);
}
