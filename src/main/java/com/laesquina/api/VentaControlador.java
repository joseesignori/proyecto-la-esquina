package com.laesquina.api;

import com.laesquina.api.dto.ProductoDto;
import com.laesquina.api.dto.ResultadoVentaDto;
import com.laesquina.api.dto.ValidarLineaSolicitud;
import com.laesquina.api.dto.VentaDto;
import com.laesquina.api.dto.VentaSolicitud;
import com.laesquina.dominio.excepciones.ReglaNegocioException;
import com.laesquina.servicio.ResultadoVenta;
import com.laesquina.servicio.VentaServicio;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Ventas: validar una línea, confirmar la venta y consultar su detalle.
 * El carrito vive en el front; aquí solo se valida y se registra.
 * Disponible para propietario y vendedor.
 */
@RestController
@RequestMapping("/api/ventas")
public class VentaControlador {

    private final VentaServicio ventaServicio;

    public VentaControlador(VentaServicio ventaServicio) {
        this.ventaServicio = ventaServicio;
    }

    /**
     * Valida una línea antes de agregarla al carrito: producto activo y stock
     * suficiente. Si no se cumple, responde 400 con el mensaje de la regla.
     */
    @PostMapping("/validar-linea")
    public ProductoDto validarLinea(@RequestBody ValidarLineaSolicitud s) {
        if (s.cantidad() == null) {
            throw new ReglaNegocioException("Ingrese la cantidad.");
        }
        int yaEnCarrito = s.cantidadEnCarrito() == null ? 0 : s.cantidadEnCarrito();
        return ProductoDto.de(ventaServicio.validarLinea(s.idProducto(), yaEnCarrito, s.cantidad()));
    }

    /** Confirma la venta: total, descuento de stock y movimientos en una transacción (RN4). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResultadoVentaDto confirmar(@RequestBody VentaSolicitud solicitud, Authentication autenticacion) {
        if (solicitud == null || solicitud.lineas() == null || solicitud.lineas().isEmpty()) {
            throw new ReglaNegocioException("Agregue al menos un producto antes de confirmar la venta."); // RN2
        }
        Map<Integer, Integer> lineas = new LinkedHashMap<>();
        solicitud.lineas().forEach(l -> {
            if (l.idProducto() == null || l.cantidad() == null) {
                throw new ReglaNegocioException("Cada línea necesita producto y cantidad.");
            }
            lineas.merge(l.idProducto(), l.cantidad(), Integer::sum);
        });
        ResultadoVenta resultado = ventaServicio.confirmarVenta(lineas, autenticacion.getName());
        return new ResultadoVentaDto(VentaDto.de(resultado.getVenta()),
                resultado.getProductosEnAlerta().stream().map(ProductoDto::de).toList());
    }

    @GetMapping("/{id}")
    public VentaDto detalle(@PathVariable("id") Integer id) {
        return VentaDto.de(ventaServicio.obtener(id));
    }
}
