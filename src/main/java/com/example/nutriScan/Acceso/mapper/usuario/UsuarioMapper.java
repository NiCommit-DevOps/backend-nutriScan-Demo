package com.example.nutriScan.Acceso.mapper.usuario;

import org.springframework.stereotype.Component;

import com.example.nutriScan.Acceso.dto.usuario.AdminRequest;
import com.example.nutriScan.Acceso.dto.usuario.AdminResponse;
import com.example.nutriScan.Acceso.dto.usuario.ClienteResponse;
import com.example.nutriScan.Acceso.dto.usuario.UsuarioCreate;
import com.example.nutriScan.Acceso.dto.usuario.UsuarioResponse;
import com.example.nutriScan.Acceso.dto.usuario.UsuarioUpdate;
import com.example.nutriScan.Acceso.entity.Admin;
import com.example.nutriScan.Acceso.entity.Cliente;
import com.example.nutriScan.Acceso.entity.Rol;
import com.example.nutriScan.Acceso.entity.Usuario;

@Component
public class UsuarioMapper {

    // ---------- Create ----------

    /**
     * Construye un Usuario a partir del DTO de creación.
     * NOTA: la contraseña se asigna en crudo; el service debe codificarla
     * (passwordEncoder) antes de persistir.
     */
    public Usuario toEntity(UsuarioCreate dto) {
        if (dto == null) {
            return null;
        }
        return Usuario.builder()
                .nombre(dto.nombre())
                .apellido(dto.apellido())
                .correo(dto.correo())
                .username(dto.username())
                .passwordHash(dto.password())
                .telefono(dto.telefono())
                .sexo(dto.sexo())
                .activo(true)
                .rol(refRol(dto.idRol()))
                .build();
    }

    /** Construye el Usuario base de un admin a partir de AdminRequest. */
    public Usuario toEntity(AdminRequest dto) {
        if (dto == null) {
            return null;
        }
        return Usuario.builder()
                .nombre(dto.nombre())
                .apellido(dto.apellido())
                .correo(dto.correo())
                .username(dto.username())
                .passwordHash(dto.password())
                .telefono(dto.telefono())
                .sexo(dto.sexo())
                .activo(true)
                .rol(refRol(dto.idRol()))
                .build();
    }

    /** Construye el Admin (parte específica) a partir de AdminRequest. */
    public Admin toAdmin(AdminRequest dto, Usuario usuario) {
        if (dto == null) {
            return null;
        }
        return Admin.builder()
                .cargo(dto.cargo())
                .fechaIngreso(dto.fechaIngreso())
                .especialidad(dto.especialidad())
                .usuario(usuario)
                .build();
    }

    // ---------- Update ----------

    /** Aplica los cambios del DTO sobre un Usuario existente (update parcial). */
    public void updateEntity(Usuario entity, UsuarioUpdate dto) {
        if (entity == null || dto == null) {
            return;
        }
        if (dto.nombre() != null) {
            entity.setNombre(dto.nombre());
        }
        if (dto.apellido() != null) {
            entity.setApellido(dto.apellido());
        }
        if (dto.correo() != null) {
            entity.setCorreo(dto.correo());
        }
        if (dto.telefono() != null) {
            entity.setTelefono(dto.telefono());
        }
        if (dto.sexo() != null) {
            entity.setSexo(dto.sexo());
        }
        if (dto.idRol() != null) {
            entity.setRol(refRol(dto.idRol()));
        }
        if (dto.activo() != null) {
            entity.setActivo(dto.activo());
        }
    }

    // ---------- Response ----------

    public UsuarioResponse toResponse(Usuario entity) {
        if (entity == null) {
            return null;
        }
        return UsuarioResponse.builder()
                .idUsuario(entity.getIdUsuario())
                .nombre(entity.getNombre())
                .apellido(entity.getApellido())
                .correo(entity.getCorreo())
                .username(entity.getUsername())
                .telefono(entity.getTelefono())
                .sexo(entity.getSexo())
                .activo(entity.getActivo())
                .idRol(entity.getRol() != null ? entity.getRol().getIdRol() : null)
                .rol(nombreRol(entity))
                .build();
    }

    public ClienteResponse toClienteResponse(Usuario usuario, Cliente cliente) {
        if (usuario == null) {
            return null;
        }
        return ClienteResponse.builder()
                .idUsuario(usuario.getIdUsuario())
                .nombre(usuario.getNombre())
                .apellido(usuario.getApellido())
                .correo(usuario.getCorreo())
                .username(usuario.getUsername())
                .telefono(usuario.getTelefono())
                .sexo(usuario.getSexo())
                .activo(usuario.getActivo())
                .rol(nombreRol(usuario))
                .idCliente(cliente != null ? cliente.getIdCliente() : null)
                .peso(cliente != null ? cliente.getPeso() : null)
                .altura(cliente != null ? cliente.getAltura() : null)
                .fechaNacimiento(cliente != null ? cliente.getFechaNacimiento() : null)
                .tipoSangre(cliente != null ? cliente.getTipoSangre() : null)
                .fotoPerfil(cliente != null ? cliente.getFotoPerfil() : null)
                .build();
    }

    public AdminResponse toAdminResponse(Usuario usuario, Admin admin) {
        if (usuario == null) {
            return null;
        }
        return AdminResponse.builder()
                .idUsuario(usuario.getIdUsuario())
                .nombre(usuario.getNombre())
                .apellido(usuario.getApellido())
                .correo(usuario.getCorreo())
                .username(usuario.getUsername())
                .telefono(usuario.getTelefono())
                .sexo(usuario.getSexo())
                .activo(usuario.getActivo())
                .rol(nombreRol(usuario))
                .idAdmin(admin != null ? admin.getIdAdmin() : null)
                .cargo(admin != null ? admin.getCargo() : null)
                .fechaIngreso(admin != null ? admin.getFechaIngreso() : null)
                .especialidad(admin != null ? admin.getEspecialidad() : null)
                .build();
    }

    // ---------- Helpers ----------

    /** Referencia a un Rol solo con su id, para asociarlo sin consultarlo todo. */
    private Rol refRol(Long idRol) {
        return idRol != null ? Rol.builder().idRol(idRol).build() : null;
    }

    private String nombreRol(Usuario usuario) {
        return usuario.getRol() != null ? usuario.getRol().getNombre() : null;
    }
}
