package com.example.nutriScan.Acceso.service.perfil;

import org.springframework.web.multipart.MultipartFile;

import com.example.nutriScan.Acceso.dto.perfil.CambioPasswordRequest;
import com.example.nutriScan.Acceso.dto.perfil.PerfilPersonalResponse;
import com.example.nutriScan.Acceso.dto.perfil.PerfilPersonalUpdate;

public interface PerfilPersonalService {

    PerfilPersonalResponse obtenerMiPerfil(Long idUsuario);

    PerfilPersonalResponse actualizarMiPerfil(Long idUsuario, PerfilPersonalUpdate dto);

    void cambiarPassword(Long idUsuario, CambioPasswordRequest dto);

    /** Sube/actualiza la foto de perfil y devuelve el perfil actualizado. */
    PerfilPersonalResponse actualizarFoto(Long idUsuario, MultipartFile file);

    /** Quita la foto de perfil y devuelve el perfil actualizado. */
    PerfilPersonalResponse eliminarFoto(Long idUsuario);
}
