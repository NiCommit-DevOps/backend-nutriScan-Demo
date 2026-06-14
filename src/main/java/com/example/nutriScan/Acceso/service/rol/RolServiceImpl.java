package com.example.nutriScan.Acceso.service.rol;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.nutriScan.Acceso.dto.permiso.AssignPermiso;
import com.example.nutriScan.Acceso.dto.permiso.PermisoResponse;
import com.example.nutriScan.Acceso.dto.rol.RolCreate;
import com.example.nutriScan.Acceso.dto.rol.RolResponse;
import com.example.nutriScan.Acceso.dto.rol.RolUpdate;
import com.example.nutriScan.Acceso.entity.Permiso;
import com.example.nutriScan.Acceso.entity.Rol;
import com.example.nutriScan.Acceso.entity.RolPermiso;
import com.example.nutriScan.Acceso.mapper.permiso.PermisoMapper;
import com.example.nutriScan.Acceso.mapper.rol.RolMapper;
import com.example.nutriScan.Acceso.repository.PermisoRepository;
import com.example.nutriScan.Acceso.repository.RolPermisoRepository;
import com.example.nutriScan.Acceso.repository.RolRepository;
import com.example.nutriScan.common.exception.ConflictoException;
import com.example.nutriScan.common.exception.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RolServiceImpl implements RolService {

    private final RolRepository rolRepository;
    private final PermisoRepository permisoRepository;
    private final RolPermisoRepository rolPermisoRepository;
    private final RolMapper rolMapper;
    private final PermisoMapper permisoMapper;

    @Override
    @Transactional
    public RolResponse crear(RolCreate dto) {
        if (rolRepository.existsByNombre(dto.nombre())) {
            throw new ConflictoException("Ya existe un rol con el nombre: " + dto.nombre());
        }
        Rol rol = rolMapper.toEntity(dto);
        return rolMapper.toResponse(rolRepository.save(rol));
    }

    @Override
    @Transactional
    public RolResponse actualizar(Long id, RolUpdate dto) {
        Rol rol = buscar(id);
        if (dto.nombre() != null
                && !dto.nombre().equals(rol.getNombre())
                && rolRepository.existsByNombre(dto.nombre())) {
            throw new ConflictoException("Ya existe un rol con el nombre: " + dto.nombre());
        }
        rolMapper.updateEntity(rol, dto);
        return rolMapper.toResponse(rolRepository.save(rol));
    }

    @Override
    @Transactional(readOnly = true)
    public RolResponse obtenerPorId(Long id) {
        return rolMapper.toResponse(buscar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RolResponse> listar() {
        return rolRepository.findAll().stream()
                .map(rolMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Rol rol = buscar(id);
        rolRepository.delete(rol);
    }

    @Override
    @Transactional
    public RolResponse asignarPermiso(Long idRol, AssignPermiso dto) {
        Rol rol = buscar(idRol);
        Permiso permiso = permisoRepository.findById(dto.idPermiso())
                .orElseThrow(() -> new RecursoNoEncontradoException("Permiso", dto.idPermiso()));

        if (rolPermisoRepository.existsByRolIdRolAndPermisoIdPermiso(idRol, dto.idPermiso())) {
            throw new ConflictoException("El permiso ya está asignado a este rol");
        }

        rolPermisoRepository.save(RolPermiso.builder()
                .rol(rol)
                .permiso(permiso)
                .build());

        return rolMapper.toResponse(rol);
    }

    @Override
    @Transactional
    public void quitarPermiso(Long idRol, Long idPermiso) {
        RolPermiso rp = rolPermisoRepository.findByRolIdRolAndPermisoIdPermiso(idRol, idPermiso)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El permiso " + idPermiso + " no está asignado al rol " + idRol));
        rolPermisoRepository.delete(rp);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermisoResponse> listarPermisos(Long idRol) {
        if (!rolRepository.existsById(idRol)) {
            throw new RecursoNoEncontradoException("Rol", idRol);
        }
        return rolPermisoRepository.findByRolIdRol(idRol).stream()
                .map(RolPermiso::getPermiso)
                .map(permisoMapper::toResponse)
                .toList();
    }

    private Rol buscar(Long id) {
        return rolRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Rol", id));
    }
}
