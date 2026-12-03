package com.laesquina.dominio.movimientos;

import com.laesquina.dominio.DetalleVenta;
import com.laesquina.dominio.Producto;
import com.laesquina.dominio.Usuario;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;


@Entity
@DiscriminatorValue("SALIDA")
public class SalidaPorVenta extends MovimientoInventario {

    @OneToOne(optional = true)
    @JoinColumn(name = "id_detalle_venta", unique = true)
    private DetalleVenta detalleVenta;

    protected SalidaPorVenta() {
        // requerido por JPA
    }


    public SalidaPorVenta(DetalleVenta detalle, Usuario usuario) {
        super(detalle.getProducto(), -detalle.getCantidad(), usuario);
        this.detalleVenta = detalle;
    }


    @Override
    public void aplicar(Producto producto) {
        producto.descontarStock(-getCantidad());
    }

    @Override
    public String getTipo() {
        return "SALIDA";
    }

    @Override
    public String getReferencia() {
        if (detalleVenta == null || detalleVenta.getVenta() == null) {
            return "Venta";
        }
        return "Venta N° " + detalleVenta.getVenta().getIdVenta();
    }

    public DetalleVenta getDetalleVenta() {
        return detalleVenta;
    }
}
