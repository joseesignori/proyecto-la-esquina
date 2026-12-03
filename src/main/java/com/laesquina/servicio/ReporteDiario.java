package com.laesquina.servicio;

import com.laesquina.dominio.Producto;
import com.laesquina.dominio.Venta;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


public class ReporteDiario {

    private final LocalDate fecha;
    private final List<Venta> ventas;
    private final BigDecimal ingresos;
    private final List<ProductoVendido> productosVendidos;
    private final List<Producto> productosEnAlerta;

    public ReporteDiario(LocalDate fecha, List<Venta> ventas, BigDecimal ingresos,
                         List<ProductoVendido> productosVendidos,
                         List<Producto> productosEnAlerta) {
        this.fecha = fecha;
        this.ventas = ventas;
        this.ingresos = ingresos;
        this.productosVendidos = productosVendidos;
        this.productosEnAlerta = productosEnAlerta;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public List<Venta> getVentas() {
        return ventas;
    }

    public int getCantidadVentas() {
        return ventas.size();
    }

    public BigDecimal getIngresos() {
        return ingresos;
    }

    public List<ProductoVendido> getProductosVendidos() {
        return productosVendidos;
    }

    public long getUnidadesVendidas() {
        long total = 0;
        for (ProductoVendido p : productosVendidos) {
            total += p.getCantidad();
        }
        return total;
    }

    public List<Producto> getProductosEnAlerta() {
        return productosEnAlerta;
    }
}
