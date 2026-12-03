package com.laesquina.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.laesquina.dominio.excepciones.ReglaNegocioException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ProductoTest {

    static Producto aceiteConStock(int stock) {
        Producto aceite = new Producto("P001", "Aceite vegetal 1 L", new Categoria("Abarrotes"),
                "botella", new BigDecimal("9.50"), 5);
        if (stock > 0) {
            aceite.aumentarStock(stock);
        }
        return aceite;
    }

    @Test
    void elStockNuncaPuedeQuedarNegativo() {
        Producto aceite = aceiteConStock(12);
        assertThrows(ReglaNegocioException.class, () -> aceite.descontarStock(15));
        assertEquals(12, aceite.getStockActual());
    }

    @Test
    void descontarYAumentarCambianElStock() {
        Producto aceite = aceiteConStock(20);
        aceite.descontarStock(8);
        assertEquals(12, aceite.getStockActual());
        aceite.aumentarStock(10);
        assertEquals(22, aceite.getStockActual());
    }

    @Test
    void hayStockCompruebaLaCantidadSolicitada() {
        Producto aceite = aceiteConStock(12);
        assertTrue(aceite.hayStock(12));
        assertFalse(aceite.hayStock(15));
        assertFalse(aceite.hayStock(0));
    }

    @Test
    void estaEnAlertaCuandoElStockEsIgualOMenorAlMinimo() {
        Producto aceite = aceiteConStock(6);
        assertFalse(aceite.esStockBajo());
        aceite.descontarStock(1);
        assertTrue(aceite.esStockBajo());
    }

    @Test
    void noAceptaPrecioCeroNiNombreVacio() {
        Categoria categoria = new Categoria("Abarrotes");
        assertThrows(ReglaNegocioException.class,
                () -> new Producto("P9", "Sal", categoria, "bolsa", BigDecimal.ZERO, 1));
        assertThrows(ReglaNegocioException.class,
                () -> new Producto("P9", " ", categoria, "bolsa", BigDecimal.ONE, 1));
    }
}
