package com.laesquina.api.dto;

import com.laesquina.dominio.Venta;
import java.math.BigDecimal;
import java.util.List;

/** Venta con su detalle (hora de Lima ya formateada). */
public record VentaDto(Integer idVenta, String fecha, String atendio, BigDecimal total,
                       List<DetalleVentaDto> detalles) {

    public static VentaDto de(Venta v) {
        return new VentaDto(v.getIdVenta(), v.getFechaTexto(), v.getUsuario().getNombreCompleto(),
                v.getTotal(), v.getDetalles().stream().map(DetalleVentaDto::de).toList());
    }
}
