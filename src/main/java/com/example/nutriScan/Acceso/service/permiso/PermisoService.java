package com.example.nutriScan.Acceso.service.permiso;

import java.util.List;

import com.example.nutriScan.Acceso.dto.permiso.PermisoCreate;
import com.example.nutriScan.Acceso.dto.permiso.PermisoResponse;
import com.example.nutriScan.Acceso.dto.permiso.PermisoUpdate;

public interface PermisoService {

    PermisoResponse crear(PermisoCreate dto);

    PermisoResponse actualizar(Long id, PermisoUpdate dto);

    PermisoResponse obtenerPorId(Long id);

    List<PermisoResponse> listar();

    void eliminar(Long id);
}
