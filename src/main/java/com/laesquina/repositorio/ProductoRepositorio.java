package com.laesquina.repositorio;

import com.laesquina.dominio.Producto;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface ProductoRepositorio extends JpaRepository<Producto, Integer> {

    Optional<Producto> findByCodigo(String codigo);


    List<Producto> findByActivoTrueOrderByNombreAsc();


    @Query("select p from Producto p where p.activo = true "
            + "and p.stockActual <= p.stockMinimo order by p.nombre")
    List<Producto> buscarEnAlerta();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.idProducto = :id")
    Optional<Producto> buscarParaActualizar(@Param("id") Integer id);
}
