package com.example.nutriScan.Acceso.service.usuario;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.nutriScan.Acceso.dto.usuario.UsuarioCreate;
import com.example.nutriScan.Acceso.dto.usuario.UsuarioResponse;
import com.example.nutriScan.Acceso.dto.usuario.UsuarioUpdate;
import com.example.nutriScan.Acceso.entity.Rol;
import com.example.nutriScan.Acceso.entity.Usuario;
import com.example.nutriScan.Acceso.mapper.usuario.UsuarioMapper;
import com.example.nutriScan.Acceso.repository.RolRepository;
import com.example.nutriScan.Acceso.repository.UsuarioRepository;
import com.example.nutriScan.common.exception.ConflictoException;
import com.example.nutriScan.common.exception.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UsuarioResponse crear(UsuarioCreate dto) {
        validarUnicidad(dto.correo(), dto.username());

        Rol rol = rolRepository.findById(dto.idRol())
                .orElseThrow(() -> new RecursoNoEncontradoException("Rol", dto.idRol()));

        Usuario usuario = usuarioMapper.toEntity(dto);
        usuario.setRol(rol);
        usuario.setPasswordHash(passwordEncoder.encode(dto.password()));

        return usuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioUpdate dto) {
        Usuario usuario = buscar(id);

        if (dto.correo() != null
                && !dto.correo().equalsIgnoreCase(usuario.getCorreo())
                && usuarioRepository.existsByCorreo(dto.correo())) {
            throw new ConflictoException("El correo ya está en uso: " + dto.correo());
        }

        usuarioMapper.updateEntity(usuario, dto);

        if (dto.idRol() != null) {
            Rol rol = rolRepository.findById(dto.idRol())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Rol", dto.idRol()));
            usuario.setRol(rol);
        }

        return usuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPorId(Long id) {
        return usuarioMapper.toResponse(
                usuarioRepository.findByIdWithRol(id)
                        .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAllWithRol().stream()
                .map(usuarioMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void cambiarEstado(Long id, boolean activo) {
        Usuario usuario = buscar(id);
        usuario.setActivo(activo);
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Usuario usuario = buscar(id);
        usuarioRepository.delete(usuario);
    }

    private void validarUnicidad(String correo, String username) {
        if (correo != null && usuarioRepository.existsByCorreo(correo)) {
            throw new ConflictoException("El correo ya está en uso: " + correo);
        }
        if (usuarioRepository.existsByUsername(username)) {
            throw new ConflictoException("El username ya está en uso: " + username);
        }
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }
}
