package com.example.nutriScan.Acceso.service.sesion;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.nutriScan.Acceso.dto.login.LoginResponse;
import com.example.nutriScan.Acceso.dto.login.RefreshTokenRequest;
import com.example.nutriScan.Acceso.entity.RefreshToken;
import com.example.nutriScan.Acceso.entity.Usuario;
import com.example.nutriScan.Acceso.mapper.login.LoginMapper;
import com.example.nutriScan.Acceso.repository.RefreshTokenRepository;
import com.example.nutriScan.Acceso.repository.UsuarioRepository;
import com.example.nutriScan.Acceso.security.JwtService;
import com.example.nutriScan.common.exception.SolicitudInvalidaException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SesionServiceImpl implements SesionService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    private final LoginMapper loginMapper;

    @Override
    @Transactional
    public LoginResponse refrescar(RefreshTokenRequest dto) {
        RefreshToken stored = refreshTokenRepository.findByToken(dto.refreshToken())
                .orElseThrow(() -> new SolicitudInvalidaException("Refresh token no encontrado"));

        if (Boolean.TRUE.equals(stored.getRevocado())) {
            throw new SolicitudInvalidaException("El refresh token fue revocado");
        }
        if (stored.getFechaExpiracion().isBefore(LocalDateTime.now())
                || !jwtService.esValido(dto.refreshToken())) {
            throw new SolicitudInvalidaException("El refresh token ha expirado");
        }

        Usuario usuario = usuarioRepository
                .findActiveByUsernameOrCorreoWithAuthorities(stored.getUsuario().getUsername())
                .orElseThrow(() -> new SolicitudInvalidaException("Usuario inválido o inactivo"));

        // Rotación: revoca el actual y emite uno nuevo
        stored.setRevocado(true);
        refreshTokenRepository.save(stored);

        String nuevoAccess = jwtService.generarAccessToken(usuario.getUsername(), usuario.getIdUsuario());
        String nuevoRefresh = jwtService.generarRefreshToken(usuario.getUsername(), usuario.getIdUsuario());

        refreshTokenRepository.save(RefreshToken.builder()
                .token(nuevoRefresh)
                .usuario(usuario)
                .fechaExpiracion(LocalDateTime.now().plusSeconds(jwtService.getRefreshExpirationMs() / 1000))
                .revocado(false)
                .build());

        return loginMapper.toResponse(usuario, nuevoAccess, nuevoRefresh,
                jwtService.getAccessExpirationMs() / 1000);
    }

    @Override
    @Transactional
    public void cerrarSesion(RefreshTokenRequest dto) {
        refreshTokenRepository.findByToken(dto.refreshToken()).ifPresent(rt -> {
            rt.setRevocado(true);
            refreshTokenRepository.save(rt);
        });
    }

    @Override
    @Transactional
    public void cerrarTodas(Long idUsuario) {
        refreshTokenRepository.revocarTodosPorUsuario(idUsuario);
    }
}
