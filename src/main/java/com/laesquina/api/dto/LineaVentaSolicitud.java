package com.laesquina.api.dto;

/** Una línea de la venta: producto y cantidad. El precio lo pone el servidor. */
public record LineaVentaSolicitud(Integer idProducto, Integer cantidad) {
}
