package com.laesquina.dominio.movimientos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.laesquina.dominio.Categoria;
import com.laesquina.dominio.DetalleVenta;
import com.laesquina.dominio.Producto;
import com.laesquina.dominio.Proveedor;
import com.laesquina.dominio.Rol;
import com.laesquina.dominio.Usuario;
import com.laesquina.dominio.Venta;
import com.laesquina.dominio.excepciones.ReglaNegocioException;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;


class MovimientoInventarioTest {

    private final Usuario propietario = new Usuario("Propietario", "propietario", "hash", Rol.PROPIETARIO);
    private final Usuario vendedor = new Usuario("Vendedor", "vendedor1", "hash", Rol.VENDEDOR);
    private final Proveedor proveedor = new Proveedor("Distribuidora Santa Rosa", "987000001");

    private Producto aceite(int stock) {
        Producto p = new Producto("P001", "Aceite vegetal 1 L", new Categoria("Abarrotes"),
                "botella", new BigDecimal("9.50"), 5);
        p.aumentarStock(stock);
        return p;
    }

    @Test
    void laSalidaPorVentaDescuentaElStock() {
        Producto aceite = aceite(20);
        Venta venta = new Venta(vendedor);
        DetalleVenta detalle = venta.agregarDetalle(aceite, 8);

        SalidaPorVenta salida = new SalidaPorVenta(detalle, vendedor);
        salida.aplicar(aceite);

        assertEquals(12, aceite.getStockActual());
        assertEquals(-8, salida.getCantidad());
        assertEquals("SALIDA", salida.getTipo());
    }

    @Test
    void laEntradaAumentaElStockYExigeProveedor() {
        Producto aceite = aceite(12);
        EntradaPorReposicion entrada = new EntradaPorReposicion(aceite, 10, proveedor, propietario);
        entrada.aplicar(aceite);

        assertEquals(22, aceite.getStockActual());
        assertEquals("ENTRADA", entrada.getTipo());
        assertThrows(ReglaNegocioException.class,
                () -> new EntradaPorReposicion(aceite, 10, null, propietario));
    }

    @Test
    void elAjusteExigeMotivoYPropietario() {
        Producto aceite = aceite(12);
        assertThrows(ReglaNegocioException.class,
                () -> new AjusteInventario(aceite, -2, "  ", propietario));
        assertThrows(ReglaNegocioException.class,
                () -> new AjusteInventario(aceite, -2, "Producto dañado", vendedor));
    }

    @Test
    void elAjusteSumaOrestaSegunElSigno() {
        Producto aceite = aceite(12);
        new AjusteInventario(aceite, -2, "Producto dañado", propietario).aplicar(aceite);
        assertEquals(10, aceite.getStockActual());
        new AjusteInventario(aceite, 3, "Recuento físico", propietario).aplicar(aceite);
        assertEquals(13, aceite.getStockActual());
    }

    @Test
    void elPolimorfismoAplicaCadaTipoASuManera() {
        Producto aceite = aceite(20);
        Venta venta = new Venta(vendedor);
        DetalleVenta detalle = venta.agregarDetalle(aceite, 5);

        List<MovimientoInventario> movimientos = List.of(
                new SalidaPorVenta(detalle, vendedor),
                new EntradaPorReposicion(aceite, 10, proveedor, propietario),
                new AjusteInventario(aceite, -1, "Producto dañado", propietario));
        for (MovimientoInventario m : movimientos) {
            m.aplicar(aceite);
        }
        assertEquals(24, aceite.getStockActual());
    }
}
