package com.example.nutriScan.Acceso.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "rol_permiso", schema = "public")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class RolPermiso {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idRolPermiso;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idrol")
    private Rol rol;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idpermiso")
    private Permiso permiso;
}
