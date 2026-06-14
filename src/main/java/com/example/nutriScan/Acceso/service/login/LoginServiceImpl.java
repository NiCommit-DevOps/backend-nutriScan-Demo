package com.example.nutriScan.Acceso.service.login;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.nutriScan.Acceso.dto.login.LoginRequest;
import com.example.nutriScan.Acceso.dto.login.LoginResponse;
import com.example.nutriScan.Acceso.dto.login.SendCodeRequest;
import com.example.nutriScan.Acceso.dto.login.VerifyCodeRequest;
import com.example.nutriScan.Acceso.entity.CodigoVerificacion;
import com.example.nutriScan.Acceso.entity.RefreshToken;
import com.example.nutriScan.Acceso.entity.Usuario;
import com.example.nutriScan.Acceso.mapper.login.LoginMapper;
import com.example.nutriScan.Acceso.repository.CodigoVerificacionRepository;
import com.example.nutriScan.Acceso.repository.RefreshTokenRepository;
import com.example.nutriScan.Acceso.repository.UsuarioRepository;
import com.example.nutriScan.Acceso.security.JwtService;
import com.example.nutriScan.common.exception.RecursoNoEncontradoException;
import com.example.nutriScan.common.exception.SolicitudInvalidaException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LoginServiceImpl implements LoginService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final CodigoVerificacionRepository codigoRepository;
    private final JwtService jwtService;
    private final LoginMapper loginMapper;
    private final EmailService emailService;

    @Value("${app.verification.code-expiration-minutes}")
    private int minutosVigencia;

    @Override
    @Transactional
    public LoginResponse login(LoginRequest dto) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.identificador(), dto.password()));
        } catch (DisabledException e) {
            throw new SolicitudInvalidaException("La cuenta no está activada. Verifica tu correo.");
        } catch (BadCredentialsException e) {
            throw new SolicitudInvalidaException("Credenciales inválidas");
        }

        Usuario usuario = usuarioRepository
                .findActiveByUsernameOrCorreoWithAuthorities(dto.identificador())
                .orElseThrow(() -> new SolicitudInvalidaException("Credenciales inválidas"));

        String accessToken = jwtService.generarAccessToken(usuario.getUsername(), usuario.getIdUsuario());
        String refreshToken = jwtService.generarRefreshToken(usuario.getUsername(), usuario.getIdUsuario());
        persistirRefreshToken(usuario, refreshToken);

        return loginMapper.toResponse(usuario, accessToken, refreshToken,
                jwtService.getAccessExpirationMs() / 1000);
    }

    @Override
    @Transactional
    public void enviarCodigo(SendCodeRequest dto) {
        // No revelamos si el correo existe; solo enviamos si hay una cuenta.
        usuarioRepository.findByCorreo(dto.correo()).ifPresent(u -> enviarNuevoCodigo(dto.correo()));
    }

    @Override
    @Transactional
    public void verificarCodigo(VerifyCodeRequest dto) {
        CodigoVerificacion codigo = codigoRepository
                .findByCorreoAndCodigoAndUsadoFalse(dto.correo(), dto.codigo())
                .orElseThrow(() -> new SolicitudInvalidaException("Código inválido o ya utilizado"));

        if (codigo.getFechaExpiracion().isBefore(LocalDateTime.now())) {
            throw new SolicitudInvalidaException("El código ha expirado");
        }

        Usuario usuario = usuarioRepository.findByCorreo(dto.correo())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un usuario con el correo: " + dto.correo()));

        codigo.setUsado(true);
        codigoRepository.save(codigo);

        usuario.setActivo(true);
        usuarioRepository.save(usuario);
    }

    private void persistirRefreshToken(Usuario usuario, String token) {
        refreshTokenRepository.save(RefreshToken.builder()
                .token(token)
                .usuario(usuario)
                .fechaExpiracion(LocalDateTime.now().plusSeconds(jwtService.getRefreshExpirationMs() / 1000))
                .revocado(false)
                .build());
    }

    private void enviarNuevoCodigo(String correo) {
        codigoRepository.invalidarPendientes(correo);

        String codigo = String.format("%06d", RANDOM.nextInt(1_000_000));
        codigoRepository.save(CodigoVerificacion.builder()
                .correo(correo)
                .codigo(codigo)
                .fechaExpiracion(LocalDateTime.now().plusMinutes(minutosVigencia))
                .usado(false)
                .build());

        emailService.enviarCodigoVerificacion(correo, codigo);
    }
}
