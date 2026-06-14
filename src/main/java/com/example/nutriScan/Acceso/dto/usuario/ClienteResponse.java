package com.example.nutriScan.Acceso.dto.usuario;

import java.time.LocalDateTime;

import lombok.Builder;

@Builder
public record ClienteResponse(
        // Datos del usuario
        Long idUsuario,
        String nombre,
        String apellido,
        String correo,
        String username,
        String telefono,
        String sexo,
        Boolean activo,
        String rol,
        // Datos propios del cliente
        Long idCliente,
        Double peso,
        Double altura,
        LocalDateTime fechaNacimiento,
        String tipoSangre,
        String fotoPerfil) {
}
