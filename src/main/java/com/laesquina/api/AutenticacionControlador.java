package com.laesquina.api;

import com.laesquina.api.dto.LoginSolicitud;
import com.laesquina.api.dto.MensajeDto;
import com.laesquina.api.dto.SesionDto;
import com.laesquina.dominio.Usuario;
import com.laesquina.repositorio.UsuarioRepositorio;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api")
public class AutenticacionControlador {

    private final AuthenticationManager gestorAutenticacion;
    private final UsuarioRepositorio usuarioRepositorio;
    private final SecurityContextRepository repositorioContexto = new HttpSessionSecurityContextRepository();

    public AutenticacionControlador(AuthenticationManager gestorAutenticacion,
                                    UsuarioRepositorio usuarioRepositorio) {
        this.gestorAutenticacion = gestorAutenticacion;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> iniciarSesion(@RequestBody LoginSolicitud solicitud,
                                           HttpServletRequest peticion, HttpServletResponse respuesta) {
        try {
            Authentication autenticacion = gestorAutenticacion.authenticate(
                    new UsernamePasswordAuthenticationToken(solicitud.usuario(), solicitud.clave()));
            if (peticion.getSession(false) != null) {
                peticion.changeSessionId(); // evita la fijación de sesión
            }
            SecurityContext contexto = SecurityContextHolder.createEmptyContext();
            contexto.setAuthentication(autenticacion);
            SecurityContextHolder.setContext(contexto);
            repositorioContexto.saveContext(contexto, peticion, respuesta);
            return ResponseEntity.ok(sesionDe(autenticacion.getName()));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MensajeDto("Usuario o clave incorrectos."));
        }
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<Void> cerrarSesion(Authentication autenticacion,
                                             HttpServletRequest peticion, HttpServletResponse respuesta) {
        new SecurityContextLogoutHandler().logout(peticion, respuesta, autenticacion);
        return ResponseEntity.noContent().build();
    }

    /** Usuario con la sesión iniciada (401 si no hay). */
    @GetMapping("/sesion")
    public SesionDto sesion(Authentication autenticacion) {
        return sesionDe(autenticacion.getName());
    }

    private SesionDto sesionDe(String nombreUsuario) {
        Usuario u = usuarioRepositorio.findByUsuario(nombreUsuario).orElseThrow();
        return new SesionDto(u.getUsuario(), u.getNombreCompleto(), u.getRol().name(),
                u.getRol().getEtiqueta());
    }
}
