package com.laesquina.api.dto;

import com.laesquina.dominio.DetalleVenta;
import java.math.BigDecimal;

public record DetalleVentaDto(String codigo, String producto, int cantidad,
                              BigDecimal precioUnitario, BigDecimal subtotal) {

    public static DetalleVentaDto de(DetalleVenta d) {
        return new DetalleVentaDto(d.getProducto().getCodigo(), d.getProducto().getNombre(),
                d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal());
    }
}
