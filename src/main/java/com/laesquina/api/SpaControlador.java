package com.laesquina.api;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Entrega la aplicación Angular. Las rutas del front (por ejemplo
 * /ventas/nueva) no son archivos: se reenvían a index.html y Angular
 * decide qué pantalla mostrar. Así se puede recargar la página en cualquier ruta.
 */
@Controller
public class SpaControlador {

    @GetMapping({"/", "/login", "/acceso-denegado", "/ventas/**", "/productos/**", "/alertas",
            "/reportes/**", "/entradas", "/ajustes", "/movimientos", "/categorias", "/proveedores"})
    public String aplicacion() {
        return "forward:/index.html";
    }
}
