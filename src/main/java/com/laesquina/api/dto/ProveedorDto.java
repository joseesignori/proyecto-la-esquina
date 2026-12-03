package com.laesquina.api.dto;

import com.laesquina.dominio.Proveedor;

public record ProveedorDto(Integer idProveedor, String nombre, String telefono) {

    public static ProveedorDto de(Proveedor p) {
        return new ProveedorDto(p.getIdProveedor(), p.getNombre(), p.getTelefono());
    }
}
