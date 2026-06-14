package com.example.nutriScan.Clinico.service.enfermedad;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.nutriScan.Clinico.dto.enfermedad.EnfermedadCreate;
import com.example.nutriScan.Clinico.dto.enfermedad.EnfermedadResponse;
import com.example.nutriScan.Clinico.dto.enfermedad.EnfermedadUpdate;
import com.example.nutriScan.Clinico.entity.Enfermedad;
import com.example.nutriScan.Clinico.mappers.EnfermedadMapper;
import com.example.nutriScan.Clinico.repository.ClienteEnfermedadRepository;
import com.example.nutriScan.Clinico.repository.EnfermedadRepository;
import com.example.nutriScan.common.exception.ConflictoException;
import com.example.nutriScan.common.exception.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EnfermedadServiceImpl implements EnfermedadService {

    private final EnfermedadRepository enfermedadRepository;
    private final ClienteEnfermedadRepository clienteEnfermedadRepository;
    private final EnfermedadMapper enfermedadMapper;

    @Override
    @Transactional
    public EnfermedadResponse crear(EnfermedadCreate dto) {
        if (enfermedadRepository.existsByNombreIgnoreCase(dto.nombre())) {
            throw new ConflictoException("Ya existe una enfermedad con el nombre: " + dto.nombre());
        }
        Enfermedad entity = enfermedadMapper.toEntity(dto);
        return enfermedadMapper.toResponse(enfermedadRepository.save(entity));
    }

    @Override
    @Transactional
    public EnfermedadResponse actualizar(Long id, EnfermedadUpdate dto) {
        Enfermedad entity = buscar(id);
        if (dto.nombre() != null
                && enfermedadRepository.existsByNombreIgnoreCaseAndIdEnfermedadNot(dto.nombre(), id)) {
            throw new ConflictoException("Ya existe una enfermedad con el nombre: " + dto.nombre());
        }
        enfermedadMapper.updateEntity(entity, dto);
        return enfermedadMapper.toResponse(enfermedadRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public EnfermedadResponse obtenerPorId(Long id) {
        return enfermedadMapper.toResponse(buscar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnfermedadResponse> listar() {
        return enfermedadRepository.findAll().stream()
                .map(enfermedadMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Enfermedad entity = buscar(id);
        // Desvincula a todos los clientes antes de borrar (respaldo del ON DELETE CASCADE).
        clienteEnfermedadRepository.deleteByEnfermedadIdEnfermedad(id);
        enfermedadRepository.delete(entity);
    }

    private Enfermedad buscar(Long id) {
        return enfermedadRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Enfermedad", id));
    }
}
