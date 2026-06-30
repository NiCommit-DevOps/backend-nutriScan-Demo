package com.example.nutriScan.Producto.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.nutriScan.Producto.dto.EnfermedadProductoRequestDTO;
import com.example.nutriScan.Producto.service.EnfermedadProductoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/enfermedad-producto")
@RequiredArgsConstructor
public class EnfermedadProductoController {

    private final EnfermedadProductoService enfermedadProductoService;

    @GetMapping("/listar/{idProducto}")
   // @PreAuthorize("hasAuthority('compatibilidades.index')")
    public ResponseEntity<?> listarPorProducto(
            @PathVariable("idProducto") Long idProducto) {

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "OK");
        response.put("message", "Compatibilidades obtenidas correctamente");
        response.put("data", enfermedadProductoService.listarPorProducto(idProducto));

        return ResponseEntity.ok(response);
    }

    @PostMapping("/guardar")
   // @PreAuthorize("hasAuthority('compatibilidades.store')")
    public ResponseEntity<?> guardar(
            @Valid @RequestBody EnfermedadProductoRequestDTO dto) {

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "OK");
        response.put("message", "Compatibilidad guardada correctamente");
        response.put("data", enfermedadProductoService.guardar(dto));

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/eliminar")
   // @PreAuthorize("hasAuthority('compatibilidades.destroy')")
    public ResponseEntity<?> eliminar(
            @RequestParam("idProducto") Long idProducto,
            @RequestParam("idEnfermedad") Long idEnfermedad) {

        enfermedadProductoService.eliminar(idProducto, idEnfermedad);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "OK");
        response.put("message", "Compatibilidad eliminada correctamente");

        return ResponseEntity.ok(response);
    }
}