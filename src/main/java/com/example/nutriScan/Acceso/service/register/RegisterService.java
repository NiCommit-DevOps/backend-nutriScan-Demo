package com.example.nutriScan.Acceso.service.register;

import com.example.nutriScan.Acceso.dto.register.RegisterRequest;
import com.example.nutriScan.Acceso.dto.usuario.UsuarioResponse;

public interface RegisterService {

    /**
     * Registra un nuevo cliente (usuario inactivo) y le envía un código de
     * verificación por correo. La cuenta se activa al verificar el código.
     */
    UsuarioResponse register(RegisterRequest dto);
}
