package com.example.nutriScan.Acceso.service.usuario;

import java.util.List;

import com.example.nutriScan.Acceso.dto.usuario.UsuarioCreate;
import com.example.nutriScan.Acceso.dto.usuario.UsuarioResponse;
import com.example.nutriScan.Acceso.dto.usuario.UsuarioUpdate;

public interface UsuarioService {

    UsuarioResponse crear(UsuarioCreate dto);

    UsuarioResponse actualizar(Long id, UsuarioUpdate dto);

    UsuarioResponse obtenerPorId(Long id);

    List<UsuarioResponse> listar();

    void cambiarEstado(Long id, boolean activo);

    void eliminar(Long id);
}
