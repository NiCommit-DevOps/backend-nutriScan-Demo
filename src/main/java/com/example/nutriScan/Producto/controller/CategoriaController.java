package com.example.nutriScan.Producto.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.nutriScan.Producto.dto.CategoriaRequestDTO;
import com.example.nutriScan.Producto.dto.CategoriaResponseDTO;
import com.example.nutriScan.Producto.service.CategoriaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService categoriaService;

    @GetMapping("/listar")
    //@PreAuthorize("hasAuthority('categorias.index')")
    public ResponseEntity<?> listarCategorias() {
        List<CategoriaResponseDTO> categorias = categoriaService.listarCategorias();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "OK");
        response.put("message", "Listado de categorías obtenido correctamente");
        response.put("data", categorias);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/crear")
    //@PreAuthorize("hasAuthority('categorias.store')")
    public ResponseEntity<?> crearCategoria(
            @Valid @RequestBody CategoriaRequestDTO dto) {

        CategoriaResponseDTO categoria = categoriaService.crearCategoria(dto);

       Map<String, Object> response = new LinkedHashMap<>();
       response.put("status", "OK");
       response.put("message", "Categoría creada correctamente");
       response.put("data", categoria);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/editar/{idCategoria}")
    //@PreAuthorize("hasAuthority('categorias.update')")
    public ResponseEntity<?> editarCategoria(
            @PathVariable("idCategoria") Long idCategoria,
            @Valid @RequestBody CategoriaRequestDTO dto) {

        CategoriaResponseDTO categoria = categoriaService.editarCategoria(idCategoria, dto);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "OK");
        response.put("message", "Categoría editada correctamente");
        response.put("data", categoria);

        return ResponseEntity.ok(response);
    }
}