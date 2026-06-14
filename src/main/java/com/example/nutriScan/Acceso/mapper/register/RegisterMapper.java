package com.example.nutriScan.Acceso.mapper.register;

import org.springframework.stereotype.Component;

import com.example.nutriScan.Acceso.dto.register.RegisterRequest;
import com.example.nutriScan.Acceso.entity.Usuario;

@Component
public class RegisterMapper {

    /**
     * Construye un Usuario a partir del registro público.
     * NOTA: la contraseña se asigna en crudo; el service debe codificarla
     * (passwordEncoder) y asignar el rol de cliente antes de persistir.
     */
    public Usuario toEntity(RegisterRequest dto) {
        if (dto == null) {
            return null;
        }
        return Usuario.builder()
                .nombre(dto.nombre())
                .apellido(dto.apellido())
                .correo(dto.correo())
                .username(dto.username())
                .passwordHash(dto.password())
                .telefono(dto.telefono())
                .sexo(dto.sexo())
                .activo(true)
                .build();
    }
}
