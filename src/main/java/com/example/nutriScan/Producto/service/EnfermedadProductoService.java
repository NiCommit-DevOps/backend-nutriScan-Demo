package com.example.nutriScan.Producto.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.nutriScan.Clinico.repository.EnfermedadRepository;
import com.example.nutriScan.Producto.dto.EnfermedadProductoRequestDTO;
import com.example.nutriScan.Producto.dto.EnfermedadProductoResponseDTO;
import com.example.nutriScan.Producto.entity.EnfermedadProducto;
import com.example.nutriScan.Producto.mappers.EnfermedadProductoMapper;
import com.example.nutriScan.Producto.repository.EnfermedadProductoRepository;
import com.example.nutriScan.Producto.repository.ProductoRepository;

import lombok.RequiredArgsConstructor;
@Service
@RequiredArgsConstructor
public class EnfermedadProductoService {

    private final EnfermedadProductoRepository enfermedadProductoRepository;
    private final ProductoRepository productoRepository;
    private final EnfermedadRepository enfermedadRepository;

    public List<EnfermedadProductoResponseDTO> listarPorProducto(Long idProducto) {

        validarIdProducto(idProducto);

        if (!productoRepository.existsById(idProducto)) {
            throw new IllegalArgumentException("El producto no existe");
        }

        return enfermedadProductoRepository.listarPorProducto(idProducto)
                .stream()
                .map(EnfermedadProductoMapper::toResponseDTO)
                .toList();
    }

    @Transactional
    public EnfermedadProductoResponseDTO guardar(EnfermedadProductoRequestDTO dto) {

        validarRequest(dto);

        if (!productoRepository.existsById(dto.getIdProducto())) {
            throw new IllegalArgumentException("El producto no existe");
        }

        if (!enfermedadRepository.existsById(dto.getIdEnfermedad())) {
            throw new IllegalArgumentException("La enfermedad no existe");
        }

        String nivel = dto.getNivelCompatibilidad().trim().toUpperCase();

        EnfermedadProducto relacion = enfermedadProductoRepository
                .buscarRelacion(dto.getIdProducto(), dto.getIdEnfermedad())
                .orElseGet(() -> EnfermedadProducto.builder()
                        .idProducto(dto.getIdProducto())
                        .idEnfermedad(dto.getIdEnfermedad())
                        .build());

        relacion.setNivelCompatibilidad(nivel);

        EnfermedadProducto guardado = enfermedadProductoRepository.save(relacion);

        return EnfermedadProductoMapper.toResponseDTO(guardado);
    }

    @Transactional
    public void eliminar(Long idProducto, Long idEnfermedad) {

        validarIdProducto(idProducto);

        if (idEnfermedad == null || idEnfermedad <= 0) {
            throw new IllegalArgumentException("El idEnfermedad es inválido");
        }

        EnfermedadProducto relacion = enfermedadProductoRepository
                .buscarRelacion(idProducto, idEnfermedad)
                .orElseThrow(() -> new IllegalArgumentException("La relación no existe"));

        enfermedadProductoRepository.deleteById(relacion.getIdEnfermedadProducto());
    }

    private void validarRequest(EnfermedadProductoRequestDTO dto) {

        if (dto == null) {
            throw new IllegalArgumentException("Los datos son obligatorios");
        }

        validarIdProducto(dto.getIdProducto());

        if (dto.getIdEnfermedad() == null || dto.getIdEnfermedad() <= 0) {
            throw new IllegalArgumentException("El idEnfermedad es inválido");
        }

        if (dto.getNivelCompatibilidad() == null || dto.getNivelCompatibilidad().trim().isEmpty()) {
            throw new IllegalArgumentException("El nivel de compatibilidad es obligatorio");
        }

        String nivel = dto.getNivelCompatibilidad().trim().toUpperCase();

        if (!nivel.equals("RECOMENDADO")
                && !nivel.equals("RIESGOSO")
                && !nivel.equals("NO_APTO")) {
            throw new IllegalArgumentException("El nivel debe ser RECOMENDADO, RIESGOSO o NO_APTO");
        }
    }

    private void validarIdProducto(Long idProducto) {

        if (idProducto == null || idProducto <= 0) {
            throw new IllegalArgumentException("El idProducto es inválido");
        }
    }
}