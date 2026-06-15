package com.example.nutriScan.Acceso.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.nutriScan.Acceso.dto.permiso.PermisoCreate;
import com.example.nutriScan.Acceso.dto.permiso.PermisoResponse;
import com.example.nutriScan.Acceso.dto.permiso.PermisoUpdate;
import com.example.nutriScan.Acceso.service.permiso.PermisoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/permisos")
@RequiredArgsConstructor
public class PermisoController {

    private final PermisoService permisoService;

    @GetMapping
    @PreAuthorize("hasAuthority('permisos.index')")
    public ResponseEntity<List<PermisoResponse>> listar() {
        return ResponseEntity.ok(permisoService.listar());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('permisos.index')")
    public ResponseEntity<PermisoResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(permisoService.obtenerPorId(id));
    }

    // El catálogo de permisos es estático; su escritura se limita al rol ADMIN.
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PermisoResponse> crear(@Valid @RequestBody PermisoCreate dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(permisoService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PermisoResponse> actualizar(@PathVariable Long id, @Valid @RequestBody PermisoUpdate dto) {
        return ResponseEntity.ok(permisoService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        permisoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
