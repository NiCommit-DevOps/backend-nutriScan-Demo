package com.example.nutriScan.Acceso.service.perfil;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.nutriScan.Acceso.dto.perfil.CambioPasswordRequest;
import com.example.nutriScan.Acceso.dto.perfil.PerfilPersonalResponse;
import com.example.nutriScan.Acceso.dto.perfil.PerfilPersonalUpdate;
import com.example.nutriScan.Acceso.entity.Cliente;
import com.example.nutriScan.Acceso.entity.Usuario;
import com.example.nutriScan.Acceso.mapper.perfil.PerfilMapper;
import com.example.nutriScan.Acceso.repository.ClienteRepository;
import com.example.nutriScan.Acceso.repository.UsuarioRepository;
import com.example.nutriScan.common.exception.RecursoNoEncontradoException;
import com.example.nutriScan.common.exception.SolicitudInvalidaException;
import com.example.nutriScan.common.storage.FileStorageService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PerfilPersonalServiceImpl implements PerfilPersonalService {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final PerfilMapper perfilMapper;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional(readOnly = true)
    public PerfilPersonalResponse obtenerMiPerfil(Long idUsuario) {
        Usuario usuario = buscarUsuario(idUsuario);
        Cliente cliente = clienteRepository.findByUsuarioIdUsuario(idUsuario).orElse(null);
        return perfilMapper.toResponse(usuario, cliente);
    }

    @Override
    @Transactional
    public PerfilPersonalResponse actualizarMiPerfil(Long idUsuario, PerfilPersonalUpdate dto) {
        Usuario usuario = buscarUsuario(idUsuario);
        Cliente cliente = clienteRepository.findByUsuarioIdUsuario(idUsuario).orElse(null);

        perfilMapper.applyUpdate(usuario, cliente, dto);

        usuarioRepository.save(usuario);
        if (cliente != null) {
            clienteRepository.save(cliente);
        }
        return perfilMapper.toResponse(usuario, cliente);
    }

    @Override
    @Transactional
    public void cambiarPassword(Long idUsuario, CambioPasswordRequest dto) {
        Usuario usuario = buscarUsuario(idUsuario);

        if (!passwordEncoder.matches(dto.passwordActual(), usuario.getPasswordHash())) {
            throw new SolicitudInvalidaException("La contraseña actual es incorrecta");
        }
        if (!dto.passwordNueva().equals(dto.confirmarPassword())) {
            throw new SolicitudInvalidaException("La confirmación no coincide con la nueva contraseña");
        }
        if (passwordEncoder.matches(dto.passwordNueva(), usuario.getPasswordHash())) {
            throw new SolicitudInvalidaException("La nueva contraseña debe ser distinta a la actual");
        }

        usuario.setPasswordHash(passwordEncoder.encode(dto.passwordNueva()));
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public PerfilPersonalResponse actualizarFoto(Long idUsuario, MultipartFile file) {
        Usuario usuario = buscarUsuario(idUsuario);

        String url = fileStorageService.guardarImagen(file);
        usuario.setFotoPerfil(url);
        usuarioRepository.save(usuario);

        Cliente cliente = clienteRepository.findByUsuarioIdUsuario(idUsuario).orElse(null);
        return perfilMapper.toResponse(usuario, cliente);
    }

    @Override
    @Transactional
    public PerfilPersonalResponse eliminarFoto(Long idUsuario) {
        Usuario usuario = buscarUsuario(idUsuario);
        usuario.setFotoPerfil(null);
        usuarioRepository.save(usuario);

        Cliente cliente = clienteRepository.findByUsuarioIdUsuario(idUsuario).orElse(null);
        return perfilMapper.toResponse(usuario, cliente);
    }

    private Usuario buscarUsuario(Long idUsuario) {
        return usuarioRepository.findByIdWithRol(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", idUsuario));
    }
}
