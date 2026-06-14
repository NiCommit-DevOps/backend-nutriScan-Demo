package com.example.nutriScan.Acceso.dto.usuario;

import java.time.LocalDateTime;

import lombok.Builder;

@Builder
public record AdminResponse(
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
        // Datos propios del admin
        Long idAdmin,
        String cargo,
        LocalDateTime fechaIngreso,
        String especialidad) {
}
