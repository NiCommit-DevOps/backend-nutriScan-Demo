package com.example.nutriScan.Acceso.service.sesion;

import com.example.nutriScan.Acceso.dto.login.LoginResponse;
import com.example.nutriScan.Acceso.dto.login.RefreshTokenRequest;

public interface SesionService {

    /** Emite un nuevo access token (y rota el refresh) a partir de un refresh válido. */
    LoginResponse refrescar(RefreshTokenRequest dto);

    /** Revoca el refresh token indicado (logout de la sesión actual). */
    void cerrarSesion(RefreshTokenRequest dto);

    /** Revoca todos los refresh tokens del usuario (logout global). */
    void cerrarTodas(Long idUsuario);
}
