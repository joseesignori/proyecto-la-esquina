package com.laesquina.api.dto;

import java.util.List;

/** Venta a confirmar: las líneas armadas en el carrito del front. */
public record VentaSolicitud(List<LineaVentaSolicitud> lineas) {
}
