package com.example.nutriScan.Acceso.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.nutriScan.Acceso.dto.usuario.AdminRequest;
import com.example.nutriScan.Acceso.dto.usuario.AdminResponse;
import com.example.nutriScan.Acceso.service.usuario.AdminService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admins")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PostMapping
    @PreAuthorize("hasAuthority('usuarios.store')")
    public ResponseEntity<AdminResponse> crear(@Valid @RequestBody AdminRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.crear(dto));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('usuarios.index')")
    public ResponseEntity<List<AdminResponse>> listar() {
        return ResponseEntity.ok(adminService.listar());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('usuarios.index')")
    public ResponseEntity<AdminResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.obtenerPorId(id));
    }

    @GetMapping("/usuario/{idUsuario}")
    @PreAuthorize("hasAuthority('usuarios.index')")
    public ResponseEntity<AdminResponse> obtenerPorUsuario(@PathVariable Long idUsuario) {
        return ResponseEntity.ok(adminService.obtenerPorUsuario(idUsuario));
    }
}
