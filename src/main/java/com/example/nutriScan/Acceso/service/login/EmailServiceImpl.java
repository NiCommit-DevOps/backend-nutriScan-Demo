package com.example.nutriScan.Acceso.service.login;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.example.nutriScan.common.exception.SolicitudInvalidaException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String remitente;

    @Value("${app.verification.code-expiration-minutes}")
    private int minutosVigencia;

    @Override
    public void enviarCodigoVerificacion(String correo, String codigo) {
        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setFrom(remitente);
            mensaje.setTo(correo);
            mensaje.setSubject("NutriScan - Código de verificación");
            mensaje.setText("""
                    Hola,

                    Tu código de verificación es: %s

                    Este código vence en %d minutos. Si no solicitaste este código, ignora este mensaje.

                    — Equipo NutriScan
                    """.formatted(codigo, minutosVigencia));
            mailSender.send(mensaje);
        } catch (Exception e) {
            throw new SolicitudInvalidaException("No se pudo enviar el correo de verificación: " + e.getMessage());
        }
    }
}
