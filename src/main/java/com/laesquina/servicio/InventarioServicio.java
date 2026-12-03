package com.laesquina.servicio;

import com.laesquina.dominio.Producto;
import com.laesquina.dominio.Proveedor;
import com.laesquina.dominio.Usuario;
import com.laesquina.dominio.excepciones.ReglaNegocioException;
import com.laesquina.dominio.movimientos.AjusteInventario;
import com.laesquina.dominio.movimientos.EntradaPorReposicion;
import com.laesquina.dominio.movimientos.MovimientoInventario;
import com.laesquina.repositorio.MovimientoRepositorio;
import com.laesquina.repositorio.ProductoRepositorio;
import com.laesquina.repositorio.ProveedorRepositorio;
import com.laesquina.repositorio.UsuarioRepositorio;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class InventarioServicio {

    private final ProductoRepositorio productoRepositorio;
    private final ProveedorRepositorio proveedorRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final MovimientoRepositorio movimientoRepositorio;

    public InventarioServicio(ProductoRepositorio productoRepositorio,
                              ProveedorRepositorio proveedorRepositorio,
                              UsuarioRepositorio usuarioRepositorio,
                              MovimientoRepositorio movimientoRepositorio) {
        this.productoRepositorio = productoRepositorio;
        this.proveedorRepositorio = proveedorRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.movimientoRepositorio = movimientoRepositorio;
    }


    @Transactional
    public EntradaPorReposicion registrarEntrada(Integer idProducto, Integer idProveedor,
                                                 Integer cantidad, String nombreUsuario) {
        Usuario usuario = obtenerUsuario(nombreUsuario);
        if (!usuario.esPropietario()) {
            throw new ReglaNegocioException("Solo el propietario puede registrar entradas por reposición.");
        }
        if (cantidad == null) {
            throw new ReglaNegocioException("Ingrese la cantidad recibida.");
        }
        Producto producto = obtenerProductoParaActualizar(idProducto);
        if (idProveedor == null) {
            throw new ReglaNegocioException("Toda entrada exige un proveedor."); // RN5
        }
        Proveedor proveedor = proveedorRepositorio.findById(idProveedor)
                .orElseThrow(() -> new ReglaNegocioException("Proveedor no encontrado."));

        EntradaPorReposicion entrada = new EntradaPorReposicion(producto, cantidad, proveedor, usuario);
        entrada.aplicar(producto);
        return movimientoRepositorio.save(entrada);
    }


    @Transactional
    public AjusteInventario registrarAjuste(Integer idProducto, Integer cantidad,
                                            String motivo, String nombreUsuario) {
        Usuario usuario = obtenerUsuario(nombreUsuario);
        if (cantidad == null || cantidad == 0) {
            throw new ReglaNegocioException("Ingrese una cantidad distinta de cero (positiva suma, negativa resta).");
        }
        Producto producto = obtenerProductoParaActualizar(idProducto);

        AjusteInventario ajuste = new AjusteInventario(producto, cantidad, motivo, usuario);
        ajuste.aplicar(producto);
        return movimientoRepositorio.save(ajuste);
    }


    @Transactional(readOnly = true)
    public List<Producto> productosEnAlerta() {
        return productoRepositorio.buscarEnAlerta();
    }


    @Transactional(readOnly = true)
    public List<MovimientoInventario> ultimosMovimientos() {
        return movimientoRepositorio.findTop200ByOrderByIdMovimientoDesc();
    }

    private Usuario obtenerUsuario(String nombreUsuario) {
        return usuarioRepositorio.findByUsuario(nombreUsuario)
                .orElseThrow(() -> new ReglaNegocioException("Usuario no válido."));
    }

    private Producto obtenerProductoParaActualizar(Integer idProducto) {
        if (idProducto == null) {
            throw new ReglaNegocioException("Debe elegir un producto.");
        }
        Producto producto = productoRepositorio.buscarParaActualizar(idProducto)
                .orElseThrow(() -> new ReglaNegocioException("Producto no encontrado."));
        if (!producto.isActivo()) {
            throw new ReglaNegocioException("El producto " + producto.getNombre() + " no está disponible.");
        }
        return producto;
    }
}
