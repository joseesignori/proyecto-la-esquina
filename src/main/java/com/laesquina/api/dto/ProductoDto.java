package com.laesquina.api.dto;

import com.laesquina.dominio.Producto;
import java.math.BigDecimal;

/** Producto tal como lo ve el front: datos del catálogo y su estado de stock. */
public record ProductoDto(Integer idProducto, String codigo, String nombre,
                          Integer idCategoria, String categoria, String unidadMedida,
                          BigDecimal precioVenta, int stockActual, int stockMinimo,
                          boolean activo, boolean stockBajo) {

    public static ProductoDto de(Producto p) {
        return new ProductoDto(p.getIdProducto(), p.getCodigo(), p.getNombre(),
                p.getCategoria().getIdCategoria(), p.getCategoria().getNombre(),
                p.getUnidadMedida(), p.getPrecioVenta(), p.getStockActual(),
                p.getStockMinimo(), p.isActivo(), p.esStockBajo());
    }
}
