package com.example.nutriScan.Clinico.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.nutriScan.Acceso.security.CustomUserDetails;
import com.example.nutriScan.Clinico.dto.historial.DetalleDiagnosticoUpdate;
import com.example.nutriScan.Clinico.dto.historial.HistorialClinicoItem;
import com.example.nutriScan.Clinico.service.historial.HistorialClinicoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/historial-clinico")
@RequiredArgsConstructor
public class HistorialClinicoController {

    private final HistorialClinicoService historialService;

    /** Checklist del cliente autenticado. */
    @GetMapping
    @PreAuthorize("hasAuthority('historial.index')")
    public ResponseEntity<List<HistorialClinicoItem>> miHistorial(
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(historialService.obtenerChecklist(principal.getIdUsuario()));
    }

    /** Sincroniza el historial con la lista de IDs marcados (ej. [1,3,5]). */
    @PutMapping
    @PreAuthorize("hasAuthority('historial.update')")
    public ResponseEntity<List<HistorialClinicoItem>> actualizar(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestBody List<Long> idsEnfermedades) {
        return ResponseEntity.ok(historialService.actualizar(principal.getIdUsuario(), idsEnfermedades));
    }

    /** Edita fecha de diagnóstico / observaciones de una enfermedad ya vinculada. */
    @PutMapping("/{idEnfermedad}/detalle")
    @PreAuthorize("hasAuthority('historial.update')")
    public ResponseEntity<HistorialClinicoItem> actualizarDetalle(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long idEnfermedad,
            @Valid @RequestBody DetalleDiagnosticoUpdate dto) {
        return ResponseEntity.ok(
                historialService.actualizarDetalle(principal.getIdUsuario(), idEnfermedad, dto));
    }
}
