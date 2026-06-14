package com.example.nutriScan.Acceso.config;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.nutriScan.Acceso.entity.Admin;
import com.example.nutriScan.Acceso.entity.Rol;
import com.example.nutriScan.Acceso.entity.Usuario;
import com.example.nutriScan.Acceso.repository.AdminRepository;
import com.example.nutriScan.Acceso.repository.RolRepository;
import com.example.nutriScan.Acceso.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Siembra datos mínimos al arrancar: roles base (ADMIN, CLIENTE) y un usuario
 * administrador inicial. Es idempotente: no duplica si ya existen.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final String ROL_ADMIN = "ADMIN";
    private static final String ROL_CLIENTE = "CLIENTE";

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin.username:admin}")
    private String adminUsername;

    @Value("${app.seed.admin.correo:admin@nutriscan.com}")
    private String adminCorreo;

    @Value("${app.seed.admin.password:Admin1234}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(String... args) {
        Rol rolAdmin = obtenerOCrearRol(ROL_ADMIN, "Administrador del sistema");
        obtenerOCrearRol(ROL_CLIENTE, "Cliente de la aplicación");

        if (!usuarioRepository.existsByUsername(adminUsername)) {
            Usuario usuario = Usuario.builder()
                    .nombre("Administrador")
                    .apellido("NutriScan")
                    .correo(adminCorreo)
                    .username(adminUsername)
                    .passwordHash(passwordEncoder.encode(adminPassword))
                    .sexo("O")
                    .activo(true)
                    .rol(rolAdmin)
                    .build();
            usuario = usuarioRepository.save(usuario);

            adminRepository.save(Admin.builder()
                    .cargo("Super Admin")
                    .fechaIngreso(LocalDateTime.now())
                    .especialidad("Gestión")
                    .usuario(usuario)
                    .build());

            log.info("Usuario administrador inicial creado: {}", adminUsername);
        }
    }

    private Rol obtenerOCrearRol(String nombre, String descripcion) {
        return rolRepository.findByNombre(nombre)
                .orElseGet(() -> rolRepository.save(Rol.builder()
                        .nombre(nombre)
                        .descripcion(descripcion)
                        .activo(true)
                        .build()));
    }
}
