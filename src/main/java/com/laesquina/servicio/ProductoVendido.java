package com.laesquina.servicio;

import java.math.BigDecimal;


public class ProductoVendido {

    private final String codigo;
    private final String nombre;
    private final long cantidad;
    private final BigDecimal importe;

    public ProductoVendido(String codigo, String nombre, Long cantidad, BigDecimal importe) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.cantidad = cantidad == null ? 0 : cantidad;
        this.importe = importe == null ? BigDecimal.ZERO : importe;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public long getCantidad() {
        return cantidad;
    }

    public BigDecimal getImporte() {
        return importe;
    }
}
