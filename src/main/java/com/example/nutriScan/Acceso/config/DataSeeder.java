package com.example.nutriScan.Acceso.config;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.nutriScan.Acceso.entity.Admin;
import com.example.nutriScan.Acceso.entity.Permiso;
import com.example.nutriScan.Acceso.entity.Rol;
import com.example.nutriScan.Acceso.entity.RolPermiso;
import com.example.nutriScan.Acceso.entity.Usuario;
import com.example.nutriScan.Acceso.repository.AdminRepository;
import com.example.nutriScan.Acceso.repository.PermisoRepository;
import com.example.nutriScan.Acceso.repository.RolPermisoRepository;
import com.example.nutriScan.Acceso.repository.RolRepository;
import com.example.nutriScan.Acceso.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Siembra datos mínimos al arrancar: roles base (ADMIN, CLIENTE), el catálogo de
 * permisos (recurso.accion) asignados al ADMIN, y un usuario administrador inicial.
 * Es idempotente: no duplica lo que ya existe.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final String ROL_ADMIN = "ADMIN";
    private static final String ROL_CLIENTE = "CLIENTE";

    /** Catálogo de permisos { nombre, descripción }. El prefijo (antes del punto) agrupa en la UI. */
    private static final String[][] PERMISOS = {
            // Usuarios
            { "usuarios.index", "Listar usuarios" },
            { "usuarios.store", "Crear usuarios" },
            { "usuarios.update", "Editar usuarios" },
            { "usuarios.destroy", "Eliminar usuarios" },
            { "usuarios.estado", "Activar o desactivar usuarios" },
            // Roles
            { "roles.index", "Listar roles" },
            { "roles.store", "Crear roles" },
            { "roles.update", "Editar roles" },
            { "roles.destroy", "Eliminar roles" },
            { "roles.permisos", "Gestionar permisos de roles" },
            // Permisos
            { "permisos.index", "Listar permisos" },
            // Enfermedades (Clínico)
            { "enfermedades.index", "Listar enfermedades" },
            { "enfermedades.store", "Crear enfermedades" },
            { "enfermedades.update", "Editar enfermedades" },
            { "enfermedades.destroy", "Eliminar enfermedades" },
            // Historial clínico (Cliente)
            { "historial.index", "Ver historial clínico propio" },
            { "historial.update", "Actualizar historial clínico propio" },
            // Productos (Alimentario)
            { "productos.index", "Listar productos" },
            { "productos.store", "Crear productos" },
            { "productos.update", "Editar productos" },
            { "productos.destroy", "Eliminar productos" },
            // Categorías (Alimentario)
            { "categorias.index", "Listar categorías" },
            { "categorias.store", "Crear categorías" },
            { "categorias.update", "Editar categorías" },
            { "categorias.destroy", "Eliminar categorías" },
            // Escaneo e IA (Cliente)
            { "escaneos.store", "Registrar escaneos propios" },
            { "escaneos.index", "Ver historial de escaneos propio" },
            { "escaneos.chat", "Conversar con el asistente nutricional" },
    };

    /** Permisos que se asignan por defecto al rol CLIENTE. */
    private static final java.util.Set<String> PERMISOS_CLIENTE = java.util.Set.of(
            "historial.index",
            "historial.update",
            "escaneos.store",
            "escaneos.index",
            "escaneos.chat");

    private final RolRepository rolRepository;
    private final PermisoRepository permisoRepository;
    private final RolPermisoRepository rolPermisoRepository;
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
        Rol rolCliente = obtenerOCrearRol(ROL_CLIENTE, "Cliente de la aplicación");

        sembrarPermisos(rolAdmin, rolCliente);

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

    /** Crea los permisos que falten, asigna TODOS al ADMIN y el subconjunto al CLIENTE. */
    private void sembrarPermisos(Rol rolAdmin, Rol rolCliente) {
        for (String[] p : PERMISOS) {
            String nombre = p[0];
            String descripcion = p[1];
            Permiso permiso = permisoRepository.findByNombre(nombre)
                    .orElseGet(() -> permisoRepository.save(Permiso.builder()
                            .nombre(nombre)
                            .descripcion(descripcion)
                            .build()));

            asignarPermiso(rolAdmin, permiso);
            if (PERMISOS_CLIENTE.contains(nombre)) {
                asignarPermiso(rolCliente, permiso);
            }
        }
    }

    /** Vincula un permiso a un rol si aún no lo tiene. */
    private void asignarPermiso(Rol rol, Permiso permiso) {
        if (!rolPermisoRepository.existsByRolIdRolAndPermisoIdPermiso(rol.getIdRol(), permiso.getIdPermiso())) {
            rolPermisoRepository.save(RolPermiso.builder()
                    .rol(rol)
                    .permiso(permiso)
                    .build());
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
