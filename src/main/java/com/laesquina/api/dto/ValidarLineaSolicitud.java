package com.laesquina.api.dto;

/** Pregunta al servidor si una línea cabe en el stock antes de agregarla al carrito. */
public record ValidarLineaSolicitud(Integer idProducto, Integer cantidadEnCarrito, Integer cantidad) {
}
