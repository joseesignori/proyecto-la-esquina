package com.laesquina.api.dto;

import com.laesquina.dominio.Venta;
import java.math.BigDecimal;

/** Venta resumida para la lista del reporte diario. */
public record VentaResumenDto(Integer idVenta, String hora, String atendio, BigDecimal total) {

    public static VentaResumenDto de(Venta v) {
        return new VentaResumenDto(v.getIdVenta(), v.getHoraTexto(),
                v.getUsuario().getNombreCompleto(), v.getTotal());
    }
}
