package com.example.nutriScan.Acceso.mapper.rol;

import org.springframework.stereotype.Component;

import com.example.nutriScan.Acceso.dto.rol.RolCreate;
import com.example.nutriScan.Acceso.dto.rol.RolResponse;
import com.example.nutriScan.Acceso.dto.rol.RolUpdate;
import com.example.nutriScan.Acceso.entity.Rol;

@Component
public class RolMapper {

    public Rol toEntity(RolCreate dto) {
        if (dto == null) {
            return null;
        }
        return Rol.builder()
                .nombre(dto.nombre())
                .descripcion(dto.descripcion())
                .build();
    }

    public RolResponse toResponse(Rol entity) {
        if (entity == null) {
            return null;
        }
        return RolResponse.builder()
                .idRol(entity.getIdRol())
                .nombre(entity.getNombre())
                .descripcion(entity.getDescripcion())
                .activo(entity.getActivo())
                .build();
    }

    /** Aplica los cambios del DTO sobre una entidad existente (update parcial). */
    public void updateEntity(Rol entity, RolUpdate dto) {
        if (entity == null || dto == null) {
            return;
        }
        if (dto.nombre() != null) {
            entity.setNombre(dto.nombre());
        }
        if (dto.descripcion() != null) {
            entity.setDescripcion(dto.descripcion());
        }
        if (dto.activo() != null) {
            entity.setActivo(dto.activo());
        }
    }
}
