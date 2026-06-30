package com.example.nutriScan.Clinico.controller;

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

import com.example.nutriScan.Clinico.dto.enfermedad.EnfermedadCreate;
import com.example.nutriScan.Clinico.dto.enfermedad.EnfermedadResponse;
import com.example.nutriScan.Clinico.dto.enfermedad.EnfermedadUpdate;
import com.example.nutriScan.Clinico.service.enfermedad.EnfermedadService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/enfermedades")
@RequiredArgsConstructor
public class EnfermedadController {

    private final EnfermedadService enfermedadService;

    @GetMapping
    @PreAuthorize("hasAuthority('enfermedades.index')")
    public ResponseEntity<List<EnfermedadResponse>> listar() {
        return ResponseEntity.ok(enfermedadService.listar());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('enfermedades.index')")
    public ResponseEntity<EnfermedadResponse> obtener(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(enfermedadService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('enfermedades.store')")
    public ResponseEntity<EnfermedadResponse> crear(
            @Valid @RequestBody EnfermedadCreate dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(enfermedadService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('enfermedades.update')")
    public ResponseEntity<EnfermedadResponse> actualizar(
            @PathVariable("id") Long id,
            @Valid @RequestBody EnfermedadUpdate dto) {

        return ResponseEntity.ok(enfermedadService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('enfermedades.destroy')")
    public ResponseEntity<Void> eliminar(
            @PathVariable("id") Long id) {

        enfermedadService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}