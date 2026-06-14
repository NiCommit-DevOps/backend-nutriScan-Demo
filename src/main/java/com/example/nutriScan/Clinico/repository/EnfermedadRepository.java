package com.example.nutriScan.Clinico.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.nutriScan.Clinico.entity.Enfermedad;

@Repository
public interface EnfermedadRepository extends JpaRepository<Enfermedad, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdEnfermedadNot(String nombre, Long idEnfermedad);

    Optional<Enfermedad> findByNombreIgnoreCase(String nombre);
}
