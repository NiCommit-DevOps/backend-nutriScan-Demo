package com.example.nutriScan.Acceso.mapper.permiso;

import org.springframework.stereotype.Component;

import com.example.nutriScan.Acceso.dto.permiso.PermisoCreate;
import com.example.nutriScan.Acceso.dto.permiso.PermisoResponse;
import com.example.nutriScan.Acceso.dto.permiso.PermisoUpdate;
import com.example.nutriScan.Acceso.entity.Permiso;

@Component
public class PermisoMapper {

    public Permiso toEntity(PermisoCreate dto) {
        if (dto == null) {
            return null;
        }
        return Permiso.builder()
                .nombre(dto.nombre())
                .descripcion(dto.descripcion())
                .build();
    }

    public PermisoResponse toResponse(Permiso entity) {
        if (entity == null) {
            return null;
        }
        return PermisoResponse.builder()
                .idPermiso(entity.getIdPermiso())
                .nombre(entity.getNombre())
                .descripcion(entity.getDescripcion())
                .build();
    }

    /** Aplica los cambios del DTO sobre una entidad existente (update parcial). */
    public void updateEntity(Permiso entity, PermisoUpdate dto) {
        if (entity == null || dto == null) {
            return;
        }
        if (dto.nombre() != null) {
            entity.setNombre(dto.nombre());
        }
        if (dto.descripcion() != null) {
            entity.setDescripcion(dto.descripcion());
        }
    }
}
