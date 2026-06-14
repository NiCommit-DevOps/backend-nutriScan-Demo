package com.example.nutriScan.Acceso.service.permiso;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.nutriScan.Acceso.dto.permiso.PermisoCreate;
import com.example.nutriScan.Acceso.dto.permiso.PermisoResponse;
import com.example.nutriScan.Acceso.dto.permiso.PermisoUpdate;
import com.example.nutriScan.Acceso.entity.Permiso;
import com.example.nutriScan.Acceso.mapper.permiso.PermisoMapper;
import com.example.nutriScan.Acceso.repository.PermisoRepository;
import com.example.nutriScan.common.exception.ConflictoException;
import com.example.nutriScan.common.exception.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PermisoServiceImpl implements PermisoService {

    private final PermisoRepository permisoRepository;
    private final PermisoMapper permisoMapper;

    @Override
    @Transactional
    public PermisoResponse crear(PermisoCreate dto) {
        if (permisoRepository.existsByNombre(dto.nombre())) {
            throw new ConflictoException("Ya existe un permiso con el nombre: " + dto.nombre());
        }
        Permiso permiso = permisoMapper.toEntity(dto);
        return permisoMapper.toResponse(permisoRepository.save(permiso));
    }

    @Override
    @Transactional
    public PermisoResponse actualizar(Long id, PermisoUpdate dto) {
        Permiso permiso = buscar(id);
        if (dto.nombre() != null
                && !dto.nombre().equals(permiso.getNombre())
                && permisoRepository.existsByNombre(dto.nombre())) {
            throw new ConflictoException("Ya existe un permiso con el nombre: " + dto.nombre());
        }
        permisoMapper.updateEntity(permiso, dto);
        return permisoMapper.toResponse(permisoRepository.save(permiso));
    }

    @Override
    @Transactional(readOnly = true)
    public PermisoResponse obtenerPorId(Long id) {
        return permisoMapper.toResponse(buscar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermisoResponse> listar() {
        return permisoRepository.findAll().stream()
                .map(permisoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Permiso permiso = buscar(id);
        permisoRepository.delete(permiso);
    }

    private Permiso buscar(Long id) {
        return permisoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Permiso", id));
    }
}
