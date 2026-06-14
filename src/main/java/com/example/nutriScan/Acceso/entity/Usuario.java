package com.example.nutriScan.Acceso.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "usuario", schema = "public")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
    
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idUsuario;

    @NotBlank(message = "Nombre del usuario no puede estar vacío")
    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    @NotBlank(message = "Apellido del usuario no puede estar vacío")
    @Column(name = "apellido", nullable = false, length = 50)
    private String apellido;    

    @Email(message = "Correo del usuario no puede estar vacío")
    @Column(name = "correo", unique = true, length = 150)    
    private String correo;    

    @NotBlank(message = "Contraseña del usuario no puede estar vacía")
    @Column(name = "passwordHash", unique = true, length = 150) 
    private String passwordHash;
    
    @NotBlank(message = "Username no puede estar vacío")
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "telefono", length = 20)
    private String telefono;

    @NotNull(message = "Sexo no puede ser nulo")
    @Pattern(regexp = "[MFO]", message = "Sexo debe ser M, F u O")
    @Column(name = "sexo", nullable = false, length = 1)
    private String sexo;
    
    @Builder.Default
    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    @Column(name = "foto_perfil", length = 255)
    private String fotoPerfil;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idrol")
    private Rol rol;

    //Relaciones
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Cliente cliente;

    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Admin admin;

}
