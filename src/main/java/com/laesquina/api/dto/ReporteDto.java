package com.laesquina.api.dto;

import com.laesquina.servicio.ProductoVendido;
import com.laesquina.servicio.ReporteDiario;
import java.math.BigDecimal;
import java.util.List;

/** Reporte diario consolidado (OE5). */
public record ReporteDto(String fecha, int cantidadVentas, BigDecimal ingresos, long unidadesVendidas,
                         List<ProductoVendido> productosVendidos, List<VentaResumenDto> ventas,
                         List<ProductoDto> productosEnAlerta) {

    public static ReporteDto de(ReporteDiario r) {
        return new ReporteDto(r.getFecha().toString(), r.getCantidadVentas(), r.getIngresos(),
                r.getUnidadesVendidas(), r.getProductosVendidos(),
                r.getVentas().stream().map(VentaResumenDto::de).toList(),
                r.getProductosEnAlerta().stream().map(ProductoDto::de).toList());
    }
}
