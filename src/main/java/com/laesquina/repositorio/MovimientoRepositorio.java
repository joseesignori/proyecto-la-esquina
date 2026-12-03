package com.laesquina.repositorio;

import com.laesquina.dominio.movimientos.MovimientoInventario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface MovimientoRepositorio extends JpaRepository<MovimientoInventario, Integer> {


    List<MovimientoInventario> findTop200ByOrderByIdMovimientoDesc();


    @Query("select count(e) > 0 from EntradaPorReposicion e where e.proveedor.idProveedor = :idProveedor")
    boolean existeEntradaDeProveedor(@Param("idProveedor") Integer idProveedor);
}
