package com.laesquina.api;

import com.laesquina.api.dto.CategoriaDto;
import com.laesquina.api.dto.ProveedorDto;
import com.laesquina.servicio.CatalogoServicio;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Mantenimiento de categorías y proveedores*/
@RestController
@RequestMapping("/api")
public class CatalogoControlador {

    private final CatalogoServicio catalogoServicio;

    public CatalogoControlador(CatalogoServicio catalogoServicio) {
        this.catalogoServicio = catalogoServicio;
    }

    @GetMapping("/categorias")
    public List<CategoriaDto> categorias() {
        return catalogoServicio.listarCategorias().stream().map(CategoriaDto::de).toList();
    }

    @PostMapping("/categorias")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaDto crearCategoria(@RequestBody Map<String, String> cuerpo) {
        return CategoriaDto.de(catalogoServicio.crearCategoria(cuerpo.get("nombre")));
    }

    @GetMapping("/proveedores")
    public List<ProveedorDto> proveedores() {
        return catalogoServicio.listarProveedores().stream().map(ProveedorDto::de).toList();
    }

    @PostMapping("/proveedores")
    @ResponseStatus(HttpStatus.CREATED)
    public ProveedorDto crearProveedor(@RequestBody Map<String, String> cuerpo) {
        return ProveedorDto.de(catalogoServicio.crearProveedor(cuerpo.get("nombre"), cuerpo.get("telefono")));
    }

    @DeleteMapping("/proveedores/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarProveedor(@PathVariable Integer id) {
        catalogoServicio.eliminarProveedor(id);
    }
}
