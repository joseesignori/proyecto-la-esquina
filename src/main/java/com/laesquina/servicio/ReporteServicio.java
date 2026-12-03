package com.laesquina.servicio;

import com.laesquina.dominio.Formatos;
import com.laesquina.dominio.Venta;
import com.laesquina.repositorio.DetalleVentaRepositorio;
import com.laesquina.repositorio.ProductoRepositorio;
import com.laesquina.repositorio.VentaRepositorio;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReporteServicio {

    private final VentaRepositorio ventaRepositorio;
    private final DetalleVentaRepositorio detalleVentaRepositorio;
    private final ProductoRepositorio productoRepositorio;

    public ReporteServicio(VentaRepositorio ventaRepositorio,
                           DetalleVentaRepositorio detalleVentaRepositorio,
                           ProductoRepositorio productoRepositorio) {
        this.ventaRepositorio = ventaRepositorio;
        this.detalleVentaRepositorio = detalleVentaRepositorio;
        this.productoRepositorio = productoRepositorio;
    }


    public LocalDate hoy() {
        return LocalDate.now(Formatos.LIMA);
    }

    @Transactional(readOnly = true)
    public ReporteDiario generar(LocalDate fecha) {
        LocalDate dia = (fecha == null) ? hoy() : fecha;
        Instant desde = dia.atStartOfDay(Formatos.LIMA).toInstant();
        Instant hasta = dia.plusDays(1).atStartOfDay(Formatos.LIMA).toInstant();

        List<Venta> ventas = ventaRepositorio.buscarEntre(desde, hasta);
        BigDecimal ingresos = BigDecimal.ZERO;
        for (Venta v : ventas) {
            ingresos = ingresos.add(v.getTotal());
        }
        return new ReporteDiario(
                dia,
                ventas,
                ingresos,
                detalleVentaRepositorio.resumirPorProducto(desde, hasta),
                productoRepositorio.buscarEnAlerta());
    }
}
