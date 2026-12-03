package com.laesquina.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.security.crypto.password.PasswordEncoder;

@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(name = "nombre_completo", nullable = false, length = 100)
    private String nombreCompleto;

    @Column(name = "usuario", nullable = false, unique = true, length = 30)
    private String usuario;

    @Column(name = "clave_hash", nullable = false, length = 100)
    private String claveHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false, length = 15)
    private Rol rol;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    protected Usuario() {
        // requerido por JPA
    }

    public Usuario(String nombreCompleto, String usuario, String claveHash, Rol rol) {
        this.nombreCompleto = nombreCompleto;
        this.usuario = usuario;
        this.claveHash = claveHash;
        this.rol = rol;
    }


    public boolean autenticar(String claveIngresada, PasswordEncoder codificador) {
        return activo && claveIngresada != null
                && codificador.matches(claveIngresada, claveHash);
    }


    public boolean esPropietario() {
        return rol == Rol.PROPIETARIO;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getUsuario() {
        return usuario;
    }

    public Rol getRol() {
        return rol;
    }

    public boolean isActivo() {
        return activo;
    }
}
