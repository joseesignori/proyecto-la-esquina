package com.laesquina.api.dto;

/** Confirmación de una entrada o un ajuste: cuánto se movió y cómo quedó el stock. */
public record MovimientoRegistradoDto(String mensaje, String producto, int cantidad, int stockActual) {
}
