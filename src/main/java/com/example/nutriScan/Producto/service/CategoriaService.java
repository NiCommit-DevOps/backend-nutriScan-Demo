package com.example.nutriScan.Producto.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.nutriScan.Producto.dto.CategoriaRequestDTO;
import com.example.nutriScan.Producto.dto.CategoriaResponseDTO;
import com.example.nutriScan.Producto.entity.Categoria;
import com.example.nutriScan.Producto.mappers.CategoriaMapper;
import com.example.nutriScan.Producto.repository.CategoriaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public List<CategoriaResponseDTO> listarCategorias() {
        return categoriaRepository.findAll()
                .stream()
                .map(CategoriaMapper::toResponseDTO)
                .toList();
    }

    public CategoriaResponseDTO crearCategoria(CategoriaRequestDTO dto) {
        validarRequest(dto);

        String nombre = limpiarTexto(dto.getNombre());

        if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe una categoría con ese nombre");
        }

        Categoria categoria = CategoriaMapper.toEntity(dto);
        categoria.setNombre(nombre);
        categoria.setActivo(true);

        return CategoriaMapper.toResponseDTO(categoriaRepository.save(categoria));
    }

    public CategoriaResponseDTO editarCategoria(Long idCategoria, CategoriaRequestDTO dto) {
        if (idCategoria == null || idCategoria <= 0) {
            throw new IllegalArgumentException("El idCategoria es inválido");
        }

        validarRequest(dto);

        Categoria categoria = categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new IllegalArgumentException("La categoría no existe"));

        String nombre = limpiarTexto(dto.getNombre());

        if (categoriaRepository.existsByNombreIgnoreCaseAndIdCategoriaNot(nombre, idCategoria)) {
            throw new IllegalArgumentException("Ya existe otra categoría con ese nombre");
        }

        CategoriaMapper.actualizarEntity(categoria, dto);
        categoria.setNombre(nombre);

        return CategoriaMapper.toResponseDTO(categoriaRepository.save(categoria));
    }

    private void validarRequest(CategoriaRequestDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Los datos de la categoría son obligatorios");
        }

        if (limpiarTexto(dto.getNombre()) == null) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio");
        }
    }

    private String limpiarTexto(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }

        return valor.trim();
    }
}