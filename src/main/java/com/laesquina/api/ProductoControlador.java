package com.laesquina.api;

import com.laesquina.api.dto.ProductoDto;
import com.laesquina.api.dto.ProductoSolicitud;
import com.laesquina.servicio.CatalogoServicio;
import com.laesquina.servicio.VentaServicio;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Catálogo de productos. Todos los usuarios pueden consultar el stock;
 * crear, editar y activar/desactivar productos es exclusivo del propietario
 * (lo exige SeguridadConfig).
 */
@RestController
@RequestMapping("/api/productos")
public class ProductoControlador {

    private final CatalogoServicio catalogoServicio;
    private final VentaServicio ventaServicio;

    public ProductoControlador(CatalogoServicio catalogoServicio, VentaServicio ventaServicio) {
        this.catalogoServicio = catalogoServicio;
        this.ventaServicio = ventaServicio;
    }

    @GetMapping
    public List<ProductoDto> listar(@RequestParam(value = "q", required = false) String texto) {
        return catalogoServicio.listarProductos(texto).stream().map(ProductoDto::de).toList();
    }

    /** Productos activos, los que se pueden vender o reponer. */
    @GetMapping("/disponibles")
    public List<ProductoDto> disponibles() {
        return ventaServicio.productosDisponibles().stream().map(ProductoDto::de).toList();
    }

    @GetMapping("/{id}")
    public ProductoDto obtener(@PathVariable("id") Integer id) {
        return ProductoDto.de(catalogoServicio.obtenerProducto(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoDto crear(@RequestBody ProductoSolicitud s) {
        return ProductoDto.de(catalogoServicio.crearProducto(s.codigo(), s.nombre(),
                s.idCategoria(), s.unidadMedida(), s.precioVenta(), s.stockMinimo()));
    }

    @PutMapping("/{id}")
    public ProductoDto actualizar(@PathVariable("id") Integer id, @RequestBody ProductoSolicitud s) {
        return ProductoDto.de(catalogoServicio.actualizarProducto(id, s.nombre(),
                s.idCategoria(), s.unidadMedida(), s.precioVenta(), s.stockMinimo()));
    }

    @PostMapping("/{id}/estado")
    public ProductoDto cambiarEstado(@PathVariable("id") Integer id) {
        return ProductoDto.de(catalogoServicio.cambiarEstado(id));
    }
}
