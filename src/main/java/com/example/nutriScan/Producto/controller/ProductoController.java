package com.example.nutriScan.Producto.controller;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.nutriScan.Producto.dto.CambiarEstadoProductoDTO;
import com.example.nutriScan.Producto.dto.ProductoListadoDTO;
import com.example.nutriScan.Producto.dto.ProductoRequestDTO;
import com.example.nutriScan.Producto.dto.ProductoResponseDTO;
import com.example.nutriScan.Producto.service.ProductoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping("/listar")
    public ResponseEntity<?> listarProductos(
            @RequestParam(value = "nombre", required = false) String nombre,
            @RequestParam(value = "idCategoria", required = false) Long idCategoria,
            @RequestParam(value = "activo", required = false) Boolean activo,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<ProductoListadoDTO> productos =
                productoService.listarProductos(nombre, idCategoria, activo, pageable);

        Map<String, Object> data = new HashMap<>();
        data.put("productos", productos.getContent());
        data.put("totalRegistros", productos.getTotalElements());
        data.put("totalPaginas", productos.getTotalPages());
        data.put("paginaActual", productos.getNumber());
        data.put("cantidadPagina", productos.getSize());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "OK");
        response.put("message", "Listado de productos obtenido correctamente");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/crear")
    public ResponseEntity<?> crearProducto(
            @Valid @RequestBody ProductoRequestDTO dto) {

        ProductoResponseDTO producto = productoService.crearProducto(dto);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "OK");
        response.put("message", "Producto creado correctamente");
        response.put("data", producto);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/editar/{idProducto}")
    public ResponseEntity<?> editarProducto(
            @PathVariable("idProducto") Long idProducto,
            @Valid @RequestBody ProductoRequestDTO dto) {

        ProductoResponseDTO producto = productoService.editarProducto(idProducto, dto);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "OK");
        response.put("message", "Producto editado correctamente");
        response.put("data", producto);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/cambiar-estado/{idProducto}")
    public ResponseEntity<?> cambiarEstado(
            @PathVariable("idProducto") Long idProducto,
            @Valid @RequestBody CambiarEstadoProductoDTO dto) {

        ProductoResponseDTO producto = productoService.cambiarEstado(idProducto, dto);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "OK");
        response.put("message", "Estado del producto actualizado correctamente");
        response.put("data", producto);

        return ResponseEntity.ok(response);
    }
}