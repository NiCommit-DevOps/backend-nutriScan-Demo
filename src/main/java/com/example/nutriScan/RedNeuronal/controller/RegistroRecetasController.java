package com.example.nutriScan.RedNeuronal.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.nutriScan.RedNeuronal.dto.RegistroRecetasDTO;
import com.example.nutriScan.RedNeuronal.service.RegistroRecetasService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/registro-recetas")
@RequiredArgsConstructor
// @PreAuthorize("hasAuthority('historial.index')")
public class RegistroRecetasController {

    private final RegistroRecetasService registroRecetasService;

    @GetMapping("/listar")
    // @PreAuthorize("hasAuthority('registro-recetas.index')")
    public ResponseEntity<List<RegistroRecetasDTO>> listar(
            @RequestParam("idUsuario") Long idUsuario) {

        return ResponseEntity.ok(
                registroRecetasService.listar(idUsuario));
    }

}