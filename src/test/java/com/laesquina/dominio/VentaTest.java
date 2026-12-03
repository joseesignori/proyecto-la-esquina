package com.laesquina.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.laesquina.dominio.excepciones.ReglaNegocioException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;


class VentaTest {

    private final Usuario vendedor = new Usuario("Vendedor", "vendedor1", "hash", Rol.VENDEDOR);

    private Producto arroz() {
        Producto arroz = new Producto("P002", "Arroz extra 1 kg", new Categoria("Abarrotes"),
                "bolsa", new BigDecimal("4.20"), 10);
        arroz.aumentarStock(40);
        return arroz;
    }

    @Test
    void elTotalEsLaSumaDeLosSubtotales() {
        Venta venta = new Venta(vendedor);
        venta.agregarDetalle(ProductoTest.aceiteConStock(20), 8);
        venta.agregarDetalle(arroz(), 2);
        venta.confirmar();
        assertEquals(new BigDecimal("84.40"), venta.getTotal());
    }

    @Test
    void siElStockNoAlcanzaLaLineaNoSeAgrega() {
        Venta venta = new Venta(vendedor);
        Producto aceite = ProductoTest.aceiteConStock(12);
        assertThrows(ReglaNegocioException.class, () -> venta.agregarDetalle(aceite, 15));
        assertEquals(0, venta.getDetalles().size());
    }

    @Test
    void agregarElMismoProductoSumaLaCantidadEnLaMismaLinea() {
        Venta venta = new Venta(vendedor);
        Producto aceite = ProductoTest.aceiteConStock(20);
        venta.agregarDetalle(aceite, 5);
        venta.agregarDetalle(aceite, 3);
        assertEquals(1, venta.getDetalles().size());
        assertEquals(8, venta.getDetalles().get(0).getCantidad());
        assertEquals(new BigDecimal("76.00"), venta.calcularTotal());
    }

    @Test
    void unaVentaSinDetallesNoSePuedeConfirmar() {
        Venta venta = new Venta(vendedor);
        assertThrows(ReglaNegocioException.class, venta::confirmar);
    }

    @Test
    void laCantidadDeUnaLineaDebeSerMayorQueCero() {
        Venta venta = new Venta(vendedor);
        assertThrows(ReglaNegocioException.class,
                () -> venta.agregarDetalle(ProductoTest.aceiteConStock(20), 0));
    }

    @Test
    void elCambioDePrecioNoAlteraLasVentasPasadas() {
        Venta venta = new Venta(vendedor);
        Producto aceite = ProductoTest.aceiteConStock(20);
        DetalleVenta detalle = venta.agregarDetalle(aceite, 2);
        aceite.actualizarDatos("Aceite vegetal 1 L", new Categoria("Abarrotes"), "botella",
                new BigDecimal("12.00"), 5);
        assertEquals(new BigDecimal("9.50"), detalle.getPrecioUnitario());
        assertEquals(new BigDecimal("19.00"), detalle.getSubtotal());
    }
}
