package com.laesquina.repositorio;

import com.laesquina.dominio.DetalleVenta;
import com.laesquina.servicio.ProductoVendido;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface DetalleVentaRepositorio extends JpaRepository<DetalleVenta, Integer> {


    @Query("select new com.laesquina.servicio.ProductoVendido("
            + "p.codigo, p.nombre, sum(d.cantidad), sum(d.subtotal)) "
            + "from DetalleVenta d join d.producto p join d.venta v "
            + "where v.fecha >= :desde and v.fecha < :hasta "
            + "group by p.codigo, p.nombre "
            + "order by sum(d.cantidad) desc, p.nombre")
    List<ProductoVendido> resumirPorProducto(@Param("desde") Instant desde,
                                             @Param("hasta") Instant hasta);
}
