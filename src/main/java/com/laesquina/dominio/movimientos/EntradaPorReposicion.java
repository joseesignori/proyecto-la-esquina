package com.laesquina.dominio.movimientos;

import com.laesquina.dominio.Producto;
import com.laesquina.dominio.Proveedor;
import com.laesquina.dominio.Usuario;
import com.laesquina.dominio.excepciones.ReglaNegocioException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;


@Entity
@DiscriminatorValue("ENTRADA")
public class EntradaPorReposicion extends MovimientoInventario {

    @ManyToOne
    @JoinColumn(name = "id_proveedor")
    private Proveedor proveedor;

    protected EntradaPorReposicion() {
        // requerido por JPA
    }

    public EntradaPorReposicion(Producto producto, int cantidad, Proveedor proveedor, Usuario usuario) {
        super(producto, cantidad, usuario);
        if (cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad de una entrada debe ser mayor que cero.");
        }
        if (proveedor == null) {
            throw new ReglaNegocioException("Toda entrada exige un proveedor."); // RN5
        }
        this.proveedor = proveedor;
    }


    @Override
    public void aplicar(Producto producto) {
        producto.aumentarStock(getCantidad());
    }

    @Override
    public String getTipo() {
        return "ENTRADA";
    }

    @Override
    public String getReferencia() {
        return proveedor == null ? "Proveedor" : "Proveedor: " + proveedor.getNombre();
    }

    public Proveedor getProveedor() {
        return proveedor;
    }
}
