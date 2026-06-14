package com.example.nutriScan.Acceso.dto.usuario;

import lombok.Builder;

@Builder
public record UsuarioResponse(
        Long idUsuario,
        String nombre,
        String apellido,
        String correo,
        String username,
        String telefono,
        String sexo,
        Boolean activo,
        Long idRol,
        String rol) {
}
