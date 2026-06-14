package com.example.nutriScan.Acceso.mapper.perfil;

import org.springframework.stereotype.Component;

import com.example.nutriScan.Acceso.dto.perfil.PerfilPersonalResponse;
import com.example.nutriScan.Acceso.dto.perfil.PerfilPersonalUpdate;
import com.example.nutriScan.Acceso.entity.Cliente;
import com.example.nutriScan.Acceso.entity.Usuario;

@Component
public class PerfilMapper {

    public PerfilPersonalResponse toResponse(Usuario usuario, Cliente cliente) {
        if (usuario == null) {
            return null;
        }
        return PerfilPersonalResponse.builder()
                .idUsuario(usuario.getIdUsuario())
                .nombre(usuario.getNombre())
                .apellido(usuario.getApellido())
                .correo(usuario.getCorreo())
                .username(usuario.getUsername())
                .telefono(usuario.getTelefono())
                .sexo(usuario.getSexo())
                .activo(usuario.getActivo())
                .rol(usuario.getRol() != null ? usuario.getRol().getNombre() : null)
                .peso(cliente != null ? cliente.getPeso() : null)
                .altura(cliente != null ? cliente.getAltura() : null)
                .fechaNacimiento(cliente != null ? cliente.getFechaNacimiento() : null)
                .tipoSangre(cliente != null ? cliente.getTipoSangre() : null)
                .fotoPerfil(usuario.getFotoPerfil())
                .build();
    }

    /** Aplica los cambios del perfil sobre el Usuario y su Cliente (update parcial). */
    public void applyUpdate(Usuario usuario, Cliente cliente, PerfilPersonalUpdate dto) {
        if (dto == null) {
            return;
        }
        if (usuario != null) {
            if (dto.nombre() != null) {
                usuario.setNombre(dto.nombre());
            }
            if (dto.apellido() != null) {
                usuario.setApellido(dto.apellido());
            }
            if (dto.telefono() != null) {
                usuario.setTelefono(dto.telefono());
            }
            if (dto.sexo() != null) {
                usuario.setSexo(dto.sexo());
            }
        }
        if (cliente != null) {
            if (dto.peso() != null) {
                cliente.setPeso(dto.peso());
            }
            if (dto.altura() != null) {
                cliente.setAltura(dto.altura());
            }
            if (dto.fechaNacimiento() != null) {
                cliente.setFechaNacimiento(dto.fechaNacimiento());
            }
            if (dto.tipoSangre() != null) {
                cliente.setTipoSangre(dto.tipoSangre());
            }
            if (dto.fotoPerfil() != null) {
                cliente.setFotoPerfil(dto.fotoPerfil());
            }
        }
    }
}
