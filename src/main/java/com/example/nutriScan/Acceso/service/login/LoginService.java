package com.example.nutriScan.Acceso.service.login;

import com.example.nutriScan.Acceso.dto.login.LoginRequest;
import com.example.nutriScan.Acceso.dto.login.LoginResponse;
import com.example.nutriScan.Acceso.dto.login.SendCodeRequest;
import com.example.nutriScan.Acceso.dto.login.VerifyCodeRequest;

public interface LoginService {

    /** Autentica por username o correo y devuelve los tokens. */
    LoginResponse login(LoginRequest dto);

    /** (Re)genera y envía un código de verificación al correo indicado. */
    void enviarCodigo(SendCodeRequest dto);

    /** Verifica el código y activa la cuenta asociada al correo. */
    void verificarCodigo(VerifyCodeRequest dto);
}
