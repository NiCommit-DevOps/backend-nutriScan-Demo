package com.example.nutriScan.Acceso.service.login;

public interface EmailService {

    /** Envía un correo con el código de verificación al destinatario. */
    void enviarCodigoVerificacion(String correo, String codigo);
}
