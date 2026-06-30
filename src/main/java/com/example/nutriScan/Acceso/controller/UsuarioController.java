package com.example.nutriScan.Acceso.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.nutriScan.Acceso.dto.usuario.UsuarioCreate;
import com.example.nutriScan.Acceso.dto.usuario.UsuarioResponse;
import com.example.nutriScan.Acceso.dto.usuario.UsuarioUpdate;
import com.example.nutriScan.Acceso.service.usuario.UsuarioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping
    @PreAuthorize("hasAuthority('usuarios.store')")
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioCreate dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('usuarios.update')")
    public ResponseEntity<UsuarioResponse> actualizar(
            @PathVariable("id") Long id,
            @Valid @RequestBody UsuarioUpdate dto) {

        return ResponseEntity.ok(usuarioService.actualizar(id, dto));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('usuarios.index')")
    public ResponseEntity<UsuarioResponse> obtener(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(usuarioService.obtenerPorId(id));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('usuarios.index')")
    public ResponseEntity<List<UsuarioResponse>> listar() {
        return ResponseEntity.ok(usuarioService.listar());
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAuthority('usuarios.estado')")
    public ResponseEntity<Void> cambiarEstado(
            @PathVariable("id") Long id,
            @RequestParam("activo") boolean activo) {

        usuarioService.cambiarEstado(id, activo);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('usuarios.destroy')")
    public ResponseEntity<Void> eliminar(
            @PathVariable("id") Long id) {

        usuarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
