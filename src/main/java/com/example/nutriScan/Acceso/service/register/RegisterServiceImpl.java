package com.example.nutriScan.Acceso.service.register;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.example.nutriScan.Acceso.dto.register.RegisterRequest;
import com.example.nutriScan.Acceso.dto.usuario.UsuarioResponse;
import com.example.nutriScan.Acceso.entity.Cliente;
import com.example.nutriScan.Acceso.entity.Rol;
import com.example.nutriScan.Acceso.entity.Usuario;
import com.example.nutriScan.Acceso.mapper.register.RegisterMapper;
import com.example.nutriScan.Acceso.mapper.usuario.UsuarioMapper;
import com.example.nutriScan.Acceso.repository.ClienteRepository;
import com.example.nutriScan.Acceso.repository.RolRepository;
import com.example.nutriScan.Acceso.repository.UsuarioRepository;
import com.example.nutriScan.common.exception.ConflictoException;
import com.example.nutriScan.common.exception.SolicitudInvalidaException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RegisterServiceImpl implements RegisterService {

    /** Nombre del rol asignado por defecto a los registros públicos. */
    private static final String ROL_CLIENTE = "CLIENTE";

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final RolRepository rolRepository;
    private final RegisterMapper registerMapper;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UsuarioResponse register(RegisterRequest dto) {
        // Si no envían username, se usa el correo como identificador único.
        String username = StringUtils.hasText(dto.username()) ? dto.username() : dto.correo();

        if (usuarioRepository.existsByCorreo(dto.correo())) {
            throw new ConflictoException("El correo ya está en uso: " + dto.correo());
        }
        if (usuarioRepository.existsByUsername(username)) {
            throw new ConflictoException("El nombre de usuario ya está en uso: " + username);
        }

        Rol rolCliente = rolRepository.findByNombre(ROL_CLIENTE)
                .orElseThrow(() -> new SolicitudInvalidaException(
                        "No existe el rol '" + ROL_CLIENTE + "'. Debe crearse antes de registrar clientes."));

        // Registro público: queda activo y listo para iniciar sesión.
        Usuario usuario = registerMapper.toEntity(dto);
        usuario.setUsername(username);
        usuario.setRol(rolCliente);
        usuario.setPasswordHash(passwordEncoder.encode(dto.password()));
        usuario.setActivo(true);
        usuario = usuarioRepository.save(usuario);

        // Perfil de cliente con los datos físicos iniciales (si se enviaron).
        Cliente cliente = Cliente.builder()
                .usuario(usuario)
                .peso(dto.peso())
                .altura(dto.altura())
                .fechaNacimiento(dto.fechaNacimiento() != null ? dto.fechaNacimiento().atStartOfDay() : null)
                .build();
        clienteRepository.save(cliente);

        return usuarioMapper.toResponse(usuario);
    }
}
