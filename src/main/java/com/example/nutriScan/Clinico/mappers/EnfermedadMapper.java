package com.example.nutriScan.Clinico.mappers;

import org.springframework.stereotype.Component;

import com.example.nutriScan.Clinico.dto.enfermedad.EnfermedadCreate;
import com.example.nutriScan.Clinico.dto.enfermedad.EnfermedadResponse;
import com.example.nutriScan.Clinico.dto.enfermedad.EnfermedadUpdate;
import com.example.nutriScan.Clinico.entity.Enfermedad;

@Component
public class EnfermedadMapper {

    public Enfermedad toEntity(EnfermedadCreate dto) {
        if (dto == null) {
            return null;
        }
        return Enfermedad.builder()
                .nombre(dto.nombre())
                .descripcion(dto.descripcion())
                .nivelRiesgo(dto.nivelRiesgo())
                .build();
    }

    public EnfermedadResponse toResponse(Enfermedad entity) {
        if (entity == null) {
            return null;
        }
        return EnfermedadResponse.builder()
                .idEnfermedad(entity.getIdEnfermedad())
                .nombre(entity.getNombre())
                .descripcion(entity.getDescripcion())
                .nivelRiesgo(entity.getNivelRiesgo())
                .build();
    }

    public void updateEntity(Enfermedad entity, EnfermedadUpdate dto) {
        if (entity == null || dto == null) {
            return;
        }
        if (dto.nombre() != null) {
            entity.setNombre(dto.nombre());
        }
        // descripcion puede limpiarse a null intencionalmente
        entity.setDescripcion(dto.descripcion());
        if (dto.nivelRiesgo() != null) {
            entity.setNivelRiesgo(dto.nivelRiesgo());
        }
    }
}
