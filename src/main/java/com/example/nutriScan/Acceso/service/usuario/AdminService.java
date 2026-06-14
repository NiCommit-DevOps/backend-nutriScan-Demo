package com.example.nutriScan.Acceso.service.usuario;

import java.util.List;

import com.example.nutriScan.Acceso.dto.usuario.AdminRequest;
import com.example.nutriScan.Acceso.dto.usuario.AdminResponse;

public interface AdminService {

    AdminResponse crear(AdminRequest dto);

    List<AdminResponse> listar();

    AdminResponse obtenerPorId(Long idAdmin);

    AdminResponse obtenerPorUsuario(Long idUsuario);
}
