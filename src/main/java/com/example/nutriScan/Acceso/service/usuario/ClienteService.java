package com.example.nutriScan.Acceso.service.usuario;

import java.util.List;

import com.example.nutriScan.Acceso.dto.usuario.ClienteResponse;

public interface ClienteService {

    List<ClienteResponse> listar();

    ClienteResponse obtenerPorId(Long idCliente);

    ClienteResponse obtenerPorUsuario(Long idUsuario);
}
