package com.example.nutriScan.Clinico.entity;

import java.time.LocalDate;

import com.example.nutriScan.Acceso.entity.Cliente;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "cliente_enfermedad",
        schema = "public",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_cliente_enfermedad",
                columnNames = { "idcliente", "idenfermedad" }))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteEnfermedad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idClienteEnfermedad;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idcliente", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idenfermedad", nullable = false)
    private Enfermedad enfermedad;

    @Column(name = "fecha_diagnostico")
    private LocalDate fechaDiagnostico;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;
}
