package com.laesquina.repositorio;

import com.laesquina.dominio.Venta;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Acceso a datos de las ventas. */
public interface VentaRepositorio extends JpaRepository<Venta, Integer> {

    /** Ventas realizadas en el intervalo [desde, hasta), con su vendedor. */
    @Query("select v from Venta v join fetch v.usuario "
            + "where v.fecha >= :desde and v.fecha < :hasta order by v.fecha")
    List<Venta> buscarEntre(@Param("desde") Instant desde, @Param("hasta") Instant hasta);
}
