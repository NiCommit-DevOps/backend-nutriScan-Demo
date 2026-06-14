package com.example.nutriScan.Acceso.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.nutriScan.Acceso.dto.perfil.CambioPasswordRequest;
import com.example.nutriScan.Acceso.dto.perfil.PerfilPersonalResponse;
import com.example.nutriScan.Acceso.dto.perfil.PerfilPersonalUpdate;
import com.example.nutriScan.Acceso.security.CustomUserDetails;
import com.example.nutriScan.Acceso.service.perfil.PerfilPersonalService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/perfil")
@RequiredArgsConstructor
public class PerfilController {

    private final PerfilPersonalService perfilService;

    @GetMapping
    public ResponseEntity<PerfilPersonalResponse> miPerfil(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(perfilService.obtenerMiPerfil(principal.getIdUsuario()));
    }

    @PutMapping
    public ResponseEntity<PerfilPersonalResponse> actualizar(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody PerfilPersonalUpdate dto) {
        return ResponseEntity.ok(perfilService.actualizarMiPerfil(principal.getIdUsuario(), dto));
    }

    @PostMapping("/foto")
    public ResponseEntity<PerfilPersonalResponse> subirFoto(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(perfilService.actualizarFoto(principal.getIdUsuario(), file));
    }

    @DeleteMapping("/foto")
    public ResponseEntity<PerfilPersonalResponse> quitarFoto(
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(perfilService.eliminarFoto(principal.getIdUsuario()));
    }

    @PatchMapping("/password")
    public ResponseEntity<Void> cambiarPassword(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody CambioPasswordRequest dto) {
        perfilService.cambiarPassword(principal.getIdUsuario(), dto);
        return ResponseEntity.noContent().build();
    }
}
