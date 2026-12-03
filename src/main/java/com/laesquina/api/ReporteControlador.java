package com.laesquina.api;

import com.laesquina.api.dto.ReporteDto;
import com.laesquina.servicio.ReporteServicio;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Reporte diario consolidado (OE5). */
@RestController
@RequestMapping("/api/reportes")
public class ReporteControlador {

    private final ReporteServicio reporteServicio;

    public ReporteControlador(ReporteServicio reporteServicio) {
        this.reporteServicio = reporteServicio;
    }

    @GetMapping("/diario")
    public ReporteDto diario(@RequestParam(value = "fecha", required = false)
                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ReporteDto.de(reporteServicio.generar(fecha));
    }
}
