package com.laesquina.api.dto;

import com.laesquina.dominio.Categoria;

public record CategoriaDto(Integer idCategoria, String nombre) {

    public static CategoriaDto de(Categoria c) {
        return new CategoriaDto(c.getIdCategoria(), c.getNombre());
    }
}
