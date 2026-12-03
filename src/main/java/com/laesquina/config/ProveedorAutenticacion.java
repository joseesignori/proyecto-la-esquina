package com.laesquina.config;

import com.laesquina.dominio.Usuario;
import com.laesquina.repositorio.UsuarioRepositorio;
import java.util.List;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class ProveedorAutenticacion implements AuthenticationProvider {

    private final UsuarioRepositorio usuarioRepositorio;
    private final PasswordEncoder codificador;

    public ProveedorAutenticacion(UsuarioRepositorio usuarioRepositorio, PasswordEncoder codificador) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.codificador = codificador;
    }

    @Override
    public Authentication authenticate(Authentication autenticacion) throws AuthenticationException {
        String nombre = autenticacion.getName();
        Object credenciales = autenticacion.getCredentials();
        String clave = credenciales == null ? "" : credenciales.toString();

        Usuario usuario = usuarioRepositorio.findByUsuario(nombre)
                .orElseThrow(() -> new BadCredentialsException("Usuario o clave incorrectos"));
        if (!usuario.autenticar(clave, codificador)) {
            throw new BadCredentialsException("Usuario o clave incorrectos");
        }
        List<GrantedAuthority> roles =
                List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()));
        return new UsernamePasswordAuthenticationToken(usuario.getUsuario(), null, roles);
    }

    @Override
    public boolean supports(Class<?> tipo) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(tipo);
    }
}
