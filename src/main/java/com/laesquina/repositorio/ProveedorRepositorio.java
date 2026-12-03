package com.laesquina.repositorio;

import com.laesquina.dominio.Proveedor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ProveedorRepositorio extends JpaRepository<Proveedor, Integer> {

    List<Proveedor> findAllByOrderByNombreAsc();
}
