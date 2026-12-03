package com.laesquina.dominio.movimientos;

import com.laesquina.dominio.Producto;
import com.laesquina.dominio.Usuario;
import com.laesquina.dominio.excepciones.ReglaNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;


@Entity
@DiscriminatorValue("AJUSTE")
public class AjusteInventario extends MovimientoInventario {

    @Column(name = "motivo")
    private String motivo;

    protected AjusteInventario() {
        // requerido por JPA
    }

    /**
     * @param cantidad cantidad con signo: positiva suma stock, negativa lo resta
     * @param motivo   explicación obligatoria del ajuste
     * @param usuario  debe ser el propietario
     */
    public AjusteInventario(Producto producto, int cantidad, String motivo, Usuario usuario) {
        super(producto, cantidad, usuario);
        if (!usuario.esPropietario()) {
            throw new ReglaNegocioException("Solo el propietario puede registrar ajustes de inventario."); // RN5
        }
        if (motivo == null || motivo.isBlank()) {
            throw new ReglaNegocioException("Todo ajuste exige un motivo."); // RN5
        }
        this.motivo = motivo.trim();
    }


    @Override
    public void aplicar(Producto producto) {
        if (getCantidad() > 0) {
            producto.aumentarStock(getCantidad());
        } else {
            producto.descontarStock(-getCantidad());
        }
    }

    @Override
    public String getTipo() {
        return "AJUSTE";
    }

    @Override
    public String getReferencia() {
        return motivo;
    }

    public String getMotivo() {
        return motivo;
    }
}
