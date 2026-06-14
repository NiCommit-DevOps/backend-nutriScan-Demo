package com.example.nutriScan.Acceso.service.usuario;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.nutriScan.Acceso.dto.usuario.AdminRequest;
import com.example.nutriScan.Acceso.dto.usuario.AdminResponse;
import com.example.nutriScan.Acceso.entity.Admin;
import com.example.nutriScan.Acceso.entity.Rol;
import com.example.nutriScan.Acceso.entity.Usuario;
import com.example.nutriScan.Acceso.mapper.usuario.UsuarioMapper;
import com.example.nutriScan.Acceso.repository.AdminRepository;
import com.example.nutriScan.Acceso.repository.RolRepository;
import com.example.nutriScan.Acceso.repository.UsuarioRepository;
import com.example.nutriScan.common.exception.ConflictoException;
import com.example.nutriScan.common.exception.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final AdminRepository adminRepository;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public AdminResponse crear(AdminRequest dto) {
        if (dto.correo() != null && usuarioRepository.existsByCorreo(dto.correo())) {
            throw new ConflictoException("El correo ya está en uso: " + dto.correo());
        }
        if (usuarioRepository.existsByUsername(dto.username())) {
            throw new ConflictoException("El username ya está en uso: " + dto.username());
        }

        Rol rol = rolRepository.findById(dto.idRol())
                .orElseThrow(() -> new RecursoNoEncontradoException("Rol", dto.idRol()));

        Usuario usuario = usuarioMapper.toEntity(dto);
        usuario.setRol(rol);
        usuario.setPasswordHash(passwordEncoder.encode(dto.password()));
        usuario = usuarioRepository.save(usuario);

        Admin admin = usuarioMapper.toAdmin(dto, usuario);
        admin = adminRepository.save(admin);

        return usuarioMapper.toAdminResponse(usuario, admin);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminResponse> listar() {
        return adminRepository.findAll().stream()
                .map(a -> usuarioMapper.toAdminResponse(a.getUsuario(), a))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AdminResponse obtenerPorId(Long idAdmin) {
        Admin admin = adminRepository.findByIdWithUsuario(idAdmin)
                .orElseThrow(() -> new RecursoNoEncontradoException("Admin", idAdmin));
        return usuarioMapper.toAdminResponse(admin.getUsuario(), admin);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminResponse obtenerPorUsuario(Long idUsuario) {
        Admin admin = adminRepository.findByUsuarioIdUsuario(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un admin para el usuario: " + idUsuario));
        return usuarioMapper.toAdminResponse(admin.getUsuario(), admin);
    }
}
