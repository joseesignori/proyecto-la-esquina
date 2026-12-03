package com.laesquina.dominio;

import com.laesquina.dominio.excepciones.ReglaNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "proveedor")
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_proveedor")
    private Integer idProveedor;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "telefono", length = 20)
    private String telefono;

    protected Proveedor() {
        // requerido por JPA
    }

    public Proveedor(String nombre, String telefono) {
        if (nombre == null || nombre.isBlank()) {
            throw new ReglaNegocioException("El nombre del proveedor es obligatorio.");
        }
        this.nombre = nombre.trim();
        this.telefono = (telefono == null || telefono.isBlank()) ? null : telefono.trim();
    }

    public Integer getIdProveedor() {
        return idProveedor;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTelefono() {
        return telefono;
    }
}
