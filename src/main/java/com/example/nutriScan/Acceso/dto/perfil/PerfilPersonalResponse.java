package com.example.nutriScan.Acceso.dto.perfil;

import java.time.LocalDateTime;

import lombok.Builder;

@Builder
public record PerfilPersonalResponse(
        Long idUsuario,
        String nombre,
        String apellido,
        String correo,
        String username,
        String telefono,
        String sexo,
        Boolean activo,
        String rol,
        Double peso,
        Double altura,
        LocalDateTime fechaNacimiento,
        String tipoSangre,
        String fotoPerfil) {
}
