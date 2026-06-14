package com.example.nutriScan.Acceso.dto.login;

import lombok.Builder;

@Builder
public record LoginResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        Long expiresIn,
        Long idUsuario,
        String username,
        String nombre,
        String apellido,
        String correo,
        String rol,
        String fotoPerfil) {
}
