package com.example.nutriScan.Acceso.service.rol;

import java.util.List;

import com.example.nutriScan.Acceso.dto.permiso.AssignPermiso;
import com.example.nutriScan.Acceso.dto.permiso.PermisoResponse;
import com.example.nutriScan.Acceso.dto.rol.RolCreate;
import com.example.nutriScan.Acceso.dto.rol.RolResponse;
import com.example.nutriScan.Acceso.dto.rol.RolUpdate;

public interface RolService {

    RolResponse crear(RolCreate dto);

    RolResponse actualizar(Long id, RolUpdate dto);

    RolResponse obtenerPorId(Long id);

    List<RolResponse> listar();

    void eliminar(Long id);

    // ---- Gestión de permisos del rol ----

    RolResponse asignarPermiso(Long idRol, AssignPermiso dto);

    void quitarPermiso(Long idRol, Long idPermiso);

    List<PermisoResponse> listarPermisos(Long idRol);
}
