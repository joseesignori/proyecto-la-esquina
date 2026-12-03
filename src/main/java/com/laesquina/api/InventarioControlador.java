package com.laesquina.api;

import com.laesquina.api.dto.AjusteSolicitud;
import com.laesquina.api.dto.EntradaSolicitud;
import com.laesquina.api.dto.MovimientoDto;
import com.laesquina.api.dto.MovimientoRegistradoDto;
import com.laesquina.api.dto.ProductoDto;
import com.laesquina.dominio.movimientos.AjusteInventario;
import com.laesquina.dominio.movimientos.EntradaPorReposicion;
import com.laesquina.servicio.InventarioServicio;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Inventario: entradas por reposición, ajustes, alertas de stock mínimo y
 * el historial de movimientos. Entradas, ajustes y movimientos son exclusivos
 * las alertas las ven todos los usuarios.
 */
@RestController
@RequestMapping("/api")
public class InventarioControlador {

    private final InventarioServicio inventarioServicio;

    public InventarioControlador(InventarioServicio inventarioServicio) {
        this.inventarioServicio = inventarioServicio;
    }

    @PostMapping("/entradas")
    @ResponseStatus(HttpStatus.CREATED)
    public MovimientoRegistradoDto registrarEntrada(@RequestBody EntradaSolicitud s, Authentication autenticacion) {
        EntradaPorReposicion entrada = inventarioServicio.registrarEntrada(
                s.idProducto(), s.idProveedor(), s.cantidad(), autenticacion.getName());
        return new MovimientoRegistradoDto(
                "Entrada registrada: +" + entrada.getCantidad() + " de " + entrada.getProducto().getNombre()
                        + ". Stock actual: " + entrada.getProducto().getStockActual() + ".",
                entrada.getProducto().getNombre(), entrada.getCantidad(),
                entrada.getProducto().getStockActual());
    }

    @PostMapping("/ajustes")
    @ResponseStatus(HttpStatus.CREATED)
    public MovimientoRegistradoDto registrarAjuste(@RequestBody AjusteSolicitud s, Authentication autenticacion) {
        AjusteInventario ajuste = inventarioServicio.registrarAjuste(
                s.idProducto(), s.cantidad(), s.motivo(), autenticacion.getName());
        return new MovimientoRegistradoDto(
                "Ajuste registrado (" + ajuste.getCantidad() + ") en " + ajuste.getProducto().getNombre()
                        + ". Stock actual: " + ajuste.getProducto().getStockActual() + ".",
                ajuste.getProducto().getNombre(), ajuste.getCantidad(),
                ajuste.getProducto().getStockActual());
    }

    @GetMapping("/alertas")
    public List<ProductoDto> alertas() {
        return inventarioServicio.productosEnAlerta().stream().map(ProductoDto::de).toList();
    }

    @GetMapping("/movimientos")
    public List<MovimientoDto> movimientos() {
        return inventarioServicio.ultimosMovimientos().stream().map(MovimientoDto::de).toList();
    }
}
