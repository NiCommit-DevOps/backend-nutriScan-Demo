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

import com.example.nutriScan.Acceso.dto.permiso.AssignPermiso;
import com.example.nutriScan.Acceso.dto.permiso.PermisoResponse;
import com.example.nutriScan.Acceso.dto.rol.RolCreate;
import com.example.nutriScan.Acceso.dto.rol.RolResponse;
import com.example.nutriScan.Acceso.dto.rol.RolUpdate;
import com.example.nutriScan.Acceso.service.rol.RolService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RolController {

    private final RolService rolService;

    @PostMapping
    @PreAuthorize("hasAuthority('roles.store')")
    public ResponseEntity<RolResponse> crear(@Valid @RequestBody RolCreate dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rolService.crear(dto));
    }

     @PutMapping("/{id}")
     @PreAuthorize("hasAuthority('roles.index')")
    public ResponseEntity<RolResponse> actualizar(
            @PathVariable("id") Long id,
            @Valid @RequestBody RolUpdate dto) {

        return ResponseEntity.ok(rolService.actualizar(id, dto));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('roles.index')")
    public ResponseEntity<RolResponse> obtener(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(rolService.obtenerPorId(id));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('roles.index')")
    public ResponseEntity<List<RolResponse>> listar() {
        return ResponseEntity.ok(rolService.listar());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('roles.destroy')")
    public ResponseEntity<Void> eliminar(
            @PathVariable("id") Long id) {

        rolService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // ---- Permisos del rol ----

    @PostMapping("/{id}/permisos")
    @PreAuthorize("hasAuthority('roles.permisos')")
    public ResponseEntity<RolResponse> asignarPermiso(
            @PathVariable("id") Long id,
            @Valid @RequestBody AssignPermiso dto) {

        return ResponseEntity.ok(rolService.asignarPermiso(id, dto));
    }

    @DeleteMapping("/{id}/permisos/{idPermiso}")
    @PreAuthorize("hasAuthority('roles.permisos')")
    public ResponseEntity<Void> quitarPermiso(
            @PathVariable("id") Long id,
            @PathVariable("idPermiso") Long idPermiso) {

        rolService.quitarPermiso(id, idPermiso);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/permisos")
    @PreAuthorize("hasAuthority('roles.permisos')")
    public ResponseEntity<List<PermisoResponse>> listarPermisos(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(rolService.listarPermisos(id));
    }
}
