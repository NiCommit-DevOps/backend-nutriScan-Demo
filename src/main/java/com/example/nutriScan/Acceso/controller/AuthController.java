package com.example.nutriScan.Acceso.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.nutriScan.Acceso.dto.login.LoginRequest;
import com.example.nutriScan.Acceso.dto.login.LoginResponse;
import com.example.nutriScan.Acceso.dto.login.RefreshTokenRequest;
import com.example.nutriScan.Acceso.dto.login.SendCodeRequest;
import com.example.nutriScan.Acceso.dto.login.VerifyCodeRequest;
import com.example.nutriScan.Acceso.dto.register.RegisterRequest;
import com.example.nutriScan.Acceso.dto.usuario.UsuarioResponse;
import com.example.nutriScan.Acceso.security.CustomUserDetails;
import com.example.nutriScan.Acceso.service.login.LoginService;
import com.example.nutriScan.Acceso.service.register.RegisterService;
import com.example.nutriScan.Acceso.service.sesion.SesionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final LoginService loginService;
    private final RegisterService registerService;
    private final SesionService sesionService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest dto) {
        return ResponseEntity.ok(loginService.login(dto));
    }

    @PostMapping("/register")
    public ResponseEntity<UsuarioResponse> register(@Valid @RequestBody RegisterRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(registerService.register(dto));
    }

    @PostMapping("/send-code")
    public ResponseEntity<Map<String, String>> enviarCodigo(@Valid @RequestBody SendCodeRequest dto) {
        loginService.enviarCodigo(dto);
        return ResponseEntity.ok(Map.of("message", "Si el correo existe, se envió un código de verificación"));
    }

    @PostMapping("/verify-code")
    public ResponseEntity<Map<String, String>> verificarCodigo(@Valid @RequestBody VerifyCodeRequest dto) {
        loginService.verificarCodigo(dto);
        return ResponseEntity.ok(Map.of("message", "Cuenta verificada correctamente"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refrescar(@Valid @RequestBody RefreshTokenRequest dto) {
        return ResponseEntity.ok(sesionService.refrescar(dto));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshTokenRequest dto) {
        sesionService.cerrarSesion(dto);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/logout-all")
    public ResponseEntity<Void> logoutAll(@AuthenticationPrincipal CustomUserDetails principal) {
        sesionService.cerrarTodas(principal.getIdUsuario());
        return ResponseEntity.noContent().build();
    }
}
