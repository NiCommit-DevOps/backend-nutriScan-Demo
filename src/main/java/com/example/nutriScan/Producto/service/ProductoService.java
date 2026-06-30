package com.example.nutriScan.Producto.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.nutriScan.Producto.dto.CambiarEstadoProductoDTO;
import com.example.nutriScan.Producto.dto.ProductoListadoDTO;
import com.example.nutriScan.Producto.dto.ProductoRequestDTO;
import com.example.nutriScan.Producto.dto.ProductoResponseDTO;
import com.example.nutriScan.Producto.entity.Producto;
import com.example.nutriScan.Producto.mappers.ProductoMapper;
import com.example.nutriScan.Producto.repository.CategoriaRepository;
import com.example.nutriScan.Producto.repository.ProductoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public Page<ProductoListadoDTO> listarProductos(
            String nombre,
            Long idCategoria,
            Boolean activo,
            Pageable pageable) {

        if (pageable == null) {
            throw new IllegalArgumentException("La paginación es obligatoria");
        }

        if (idCategoria != null && idCategoria <= 0) {
            throw new IllegalArgumentException("El idCategoria debe ser mayor a 0");
        }

        if (idCategoria != null && !categoriaRepository.existsById(idCategoria)) {
            throw new IllegalArgumentException("La categoría indicada no existe");
        }

        String nombreFiltro = limpiarTexto(nombre);

        return productoRepository
                .listarProductosFiltrado(nombreFiltro, idCategoria, activo, pageable)
                .map(ProductoMapper::toListadoDTO);
    }

    public ProductoResponseDTO crearProducto(ProductoRequestDTO dto) {

        validarRequest(dto);

        if (!categoriaRepository.existsById(dto.getIdCategoria())) {
            throw new IllegalArgumentException("La categoría indicada no existe");
        }

        String nombre = limpiarTexto(dto.getNombre());

        if (productoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe un producto con ese nombre");
        }

        Producto producto = ProductoMapper.toEntity(dto);
        producto.setNombre(nombre);
        producto.setActivo(true);

        return ProductoMapper.toResponseDTO(productoRepository.save(producto));
    }

    public ProductoResponseDTO editarProducto(Long idProducto, ProductoRequestDTO dto) {

        if (idProducto == null || idProducto <= 0) {
            throw new IllegalArgumentException("El idProducto es inválido");
        }

        validarRequest(dto);

        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new IllegalArgumentException("El producto no existe"));

        if (!categoriaRepository.existsById(dto.getIdCategoria())) {
            throw new IllegalArgumentException("La categoría indicada no existe");
        }

        String nombre = limpiarTexto(dto.getNombre());

        if (productoRepository.existsByNombreIgnoreCaseAndIdProductoNot(nombre, idProducto)) {
            throw new IllegalArgumentException("Ya existe otro producto con ese nombre");
        }

        ProductoMapper.actualizarEntity(producto, dto);
        producto.setNombre(nombre);

        return ProductoMapper.toResponseDTO(productoRepository.save(producto));
    }

    public ProductoResponseDTO cambiarEstado(Long idProducto, CambiarEstadoProductoDTO dto) {

        if (idProducto == null || idProducto <= 0) {
            throw new IllegalArgumentException("El idProducto es inválido");
        }

        if (dto == null || dto.getActivo() == null) {
            throw new IllegalArgumentException("El estado activo es obligatorio");
        }

        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new IllegalArgumentException("El producto no existe"));

        producto.setActivo(dto.getActivo());

        return ProductoMapper.toResponseDTO(productoRepository.save(producto));
    }

    private void validarRequest(ProductoRequestDTO dto) {

        if (dto == null) {
            throw new IllegalArgumentException("Los datos del producto son obligatorios");
        }

        if (limpiarTexto(dto.getNombre()) == null) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio");
        }

        if (limpiarTexto(dto.getPorcion()) == null) {
            throw new IllegalArgumentException("La porción es obligatoria");
        }

        if (dto.getIdCategoria() == null || dto.getIdCategoria() <= 0) {
            throw new IllegalArgumentException("La categoría es obligatoria");
        }

        validarNoNegativo(dto.getCalorias(), "Las calorías");
        validarNoNegativo(dto.getGrasas(), "Las grasas");
        validarNoNegativo(dto.getAzucares(), "Los azúcares");
        validarNoNegativo(dto.getSodio(), "El sodio");
        validarNoNegativo(dto.getProteinas(), "Las proteínas");
        validarNoNegativo(dto.getCarbohidratos(), "Los carbohidratos");
    }

    private void validarNoNegativo(java.math.BigDecimal valor, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException(campo + " son obligatorias");
        }

        if (valor.compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(campo + " no pueden ser negativas");
        }
    }

    private String limpiarTexto(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }

        return valor.trim();
    }
}