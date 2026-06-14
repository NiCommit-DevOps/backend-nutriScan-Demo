package com.example.nutriScan.Acceso.security;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.example.nutriScan.Acceso.entity.Usuario;

import lombok.Getter;

/**
 * Adapta {@link Usuario} al contrato de Spring Security.
 * Las autoridades son el rol (prefijo ROLE_) y los permisos de ese rol.
 */
@Getter
public class CustomUserDetails implements UserDetails {

    private final Long idUsuario;
    private final String username;
    private final String password;
    private final boolean activo;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetails(Usuario usuario) {
        this.idUsuario = usuario.getIdUsuario();
        this.username = usuario.getUsername();
        this.password = usuario.getPasswordHash();
        this.activo = Boolean.TRUE.equals(usuario.getActivo());
        this.authorities = construirAutoridades(usuario);
    }

    private Collection<? extends GrantedAuthority> construirAutoridades(Usuario usuario) {
        List<GrantedAuthority> auths = new ArrayList<>();
        if (usuario.getRol() != null) {
            auths.add(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().getNombre()));
            if (usuario.getRol().getRolesPermiso() != null) {
                usuario.getRol().getRolesPermiso().stream()
                        .filter(rp -> rp.getPermiso() != null)
                        .map(rp -> new SimpleGrantedAuthority(rp.getPermiso().getNombre()))
                        .forEach(auths::add);
            }
        }
        return auths;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return activo;
    }
}
