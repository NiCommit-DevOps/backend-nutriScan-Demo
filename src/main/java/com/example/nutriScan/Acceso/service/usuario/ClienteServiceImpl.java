package com.example.nutriScan.Acceso.service.usuario;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.nutriScan.Acceso.dto.usuario.ClienteResponse;
import com.example.nutriScan.Acceso.entity.Cliente;
import com.example.nutriScan.Acceso.mapper.usuario.UsuarioMapper;
import com.example.nutriScan.Acceso.repository.ClienteRepository;
import com.example.nutriScan.common.exception.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final UsuarioMapper usuarioMapper;

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepository.findAll().stream()
                .map(c -> usuarioMapper.toClienteResponse(c.getUsuario(), c))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse obtenerPorId(Long idCliente) {
        Cliente cliente = clienteRepository.findByIdWithUsuario(idCliente)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente", idCliente));
        return usuarioMapper.toClienteResponse(cliente.getUsuario(), cliente);
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse obtenerPorUsuario(Long idUsuario) {
        Cliente cliente = clienteRepository.findByUsuarioIdUsuario(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un cliente para el usuario: " + idUsuario));
        return usuarioMapper.toClienteResponse(cliente.getUsuario(), cliente);
    }
}
