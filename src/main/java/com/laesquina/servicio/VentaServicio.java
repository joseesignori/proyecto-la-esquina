package com.laesquina.servicio;

import com.laesquina.dominio.DetalleVenta;
import com.laesquina.dominio.Producto;
import com.laesquina.dominio.Usuario;
import com.laesquina.dominio.Venta;
import com.laesquina.dominio.excepciones.ReglaNegocioException;
import com.laesquina.dominio.movimientos.SalidaPorVenta;
import com.laesquina.repositorio.MovimientoRepositorio;
import com.laesquina.repositorio.ProductoRepositorio;
import com.laesquina.repositorio.UsuarioRepositorio;
import com.laesquina.repositorio.VentaRepositorio;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class VentaServicio {

    private final VentaRepositorio ventaRepositorio;
    private final ProductoRepositorio productoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final MovimientoRepositorio movimientoRepositorio;

    public VentaServicio(VentaRepositorio ventaRepositorio,
                         ProductoRepositorio productoRepositorio,
                         UsuarioRepositorio usuarioRepositorio,
                         MovimientoRepositorio movimientoRepositorio) {
        this.ventaRepositorio = ventaRepositorio;
        this.productoRepositorio = productoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.movimientoRepositorio = movimientoRepositorio;
    }

    @Transactional(readOnly = true)
    public Producto validarLinea(Integer idProducto, int cantidadEnCarrito, int cantidadNueva) {
        Producto producto = obtenerProductoActivo(idProducto);
        if (cantidadNueva <= 0) {
            throw new ReglaNegocioException("La cantidad debe ser mayor que cero.");
        }
        producto.verificarStock(cantidadEnCarrito + cantidadNueva);
        return producto;
    }

    @Transactional
    public ResultadoVenta confirmarVenta(Map<Integer, Integer> lineas, String nombreUsuario) {
        if (lineas == null || lineas.isEmpty()) {
            throw new ReglaNegocioException("Agregue al menos un producto antes de confirmar la venta."); // RN2
        }
        Usuario usuario = usuarioRepositorio.findByUsuario(nombreUsuario)
                .orElseThrow(() -> new ReglaNegocioException("Usuario no válido."));

        Venta venta = new Venta(usuario);

        Map<Integer, Integer> ordenadas = new TreeMap<>(lineas);
        for (Map.Entry<Integer, Integer> linea : ordenadas.entrySet()) {
            Producto producto = productoRepositorio.buscarParaActualizar(linea.getKey())
                    .orElseThrow(() -> new ReglaNegocioException("Producto no encontrado."));
            if (!producto.isActivo()) {
                throw new ReglaNegocioException("El producto " + producto.getNombre() + " no está disponible.");
            }
            venta.agregarDetalle(producto, linea.getValue());
        }
        venta.confirmar();
        ventaRepositorio.save(venta);

        List<Producto> enAlerta = new ArrayList<>();
        for (DetalleVenta detalle : venta.getDetalles()) {
            SalidaPorVenta salida = new SalidaPorVenta(detalle, usuario);
            salida.aplicar(detalle.getProducto());
            movimientoRepositorio.save(salida);
            if (detalle.getProducto().esStockBajo()) {
                enAlerta.add(detalle.getProducto());
            }
        }
        return new ResultadoVenta(venta, enAlerta);
    }

    @Transactional(readOnly = true)
    public Venta obtener(Integer idVenta) {
        return ventaRepositorio.findById(idVenta)
                .orElseThrow(() -> new ReglaNegocioException("No existe la venta solicitada."));
    }


    @Transactional(readOnly = true)
    public List<Producto> productosDisponibles() {
        return productoRepositorio.findByActivoTrueOrderByNombreAsc();
    }


    @Transactional(readOnly = true)
    public Producto obtenerProductoActivo(Integer idProducto) {
        if (idProducto == null) {
            throw new ReglaNegocioException("Debe elegir un producto.");
        }
        Producto producto = productoRepositorio.findById(idProducto)
                .orElseThrow(() -> new ReglaNegocioException("Producto no encontrado."));
        if (!producto.isActivo()) {
            throw new ReglaNegocioException("El producto " + producto.getNombre() + " no está disponible.");
        }
        return producto;
    }
}
