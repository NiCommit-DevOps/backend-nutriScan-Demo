package com.example.nutriScan.Acceso.mapper.login;

import org.springframework.stereotype.Component;

import com.example.nutriScan.Acceso.dto.login.LoginResponse;
import com.example.nutriScan.Acceso.entity.Usuario;

@Component
public class LoginMapper {

    /** Arma la respuesta de login combinando los datos del usuario con los tokens emitidos. */
    public LoginResponse toResponse(Usuario usuario, String accessToken, String refreshToken, Long expiresIn) {
        if (usuario == null) {
            return null;
        }
        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .idUsuario(usuario.getIdUsuario())
                .username(usuario.getUsername())
                .nombre(usuario.getNombre())
                .apellido(usuario.getApellido())
                .correo(usuario.getCorreo())
                .rol(usuario.getRol() != null ? usuario.getRol().getNombre() : null)
                .fotoPerfil(usuario.getFotoPerfil())
                .build();
    }
}
