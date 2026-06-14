package com.example.nutriScan.Clinico.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.nutriScan.Clinico.entity.ClienteEnfermedad;

@Repository
public interface ClienteEnfermedadRepository extends JpaRepository<ClienteEnfermedad, Long> {

    /** Relaciones del cliente con la enfermedad cargada en el mismo fetch. */
    @Query("""
            select ce from ClienteEnfermedad ce
            join fetch ce.enfermedad
            where ce.cliente.idCliente = :idCliente
            """)
    List<ClienteEnfermedad> findByClienteIdCliente(@Param("idCliente") Long idCliente);

    Optional<ClienteEnfermedad> findByClienteIdClienteAndEnfermedadIdEnfermedad(Long idCliente, Long idEnfermedad);

    void deleteByClienteIdClienteAndEnfermedadIdEnfermedad(Long idCliente, Long idEnfermedad);

    /** Limpia las relaciones de una enfermedad (respaldo lógico del ON DELETE CASCADE). */
    void deleteByEnfermedadIdEnfermedad(Long idEnfermedad);
}
