package com.laesquina.api.dto;

import java.math.BigDecimal;

/** Datos para crear o editar un producto (el stock nunca se envía aquí). */
public record ProductoSolicitud(String codigo, String nombre, Integer idCategoria,
                                String unidadMedida, BigDecimal precioVenta, Integer stockMinimo) {
}
