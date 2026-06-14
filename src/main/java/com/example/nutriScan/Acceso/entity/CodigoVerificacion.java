package com.example.nutriScan.Acceso.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "codigo_verificacion", schema = "public")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CodigoVerificacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idCodigo;

    @Column(name = "correo", nullable = false, length = 150)
    private String correo;

    @Column(name = "codigo", nullable = false, length = 6)
    private String codigo;

    @Column(name = "fecha_expiracion", nullable = false)
    private LocalDateTime fechaExpiracion;

    @Builder.Default
    @Column(name = "usado", nullable = false)
    private Boolean usado = false;
}
