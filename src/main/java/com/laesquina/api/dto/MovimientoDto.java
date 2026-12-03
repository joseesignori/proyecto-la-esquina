package com.laesquina.api.dto;

import com.laesquina.dominio.movimientos.MovimientoInventario;

/** Fila del historial de movimientos (ENTRADA, SALIDA o AJUSTE). */
public record MovimientoDto(Integer idMovimiento, String fecha, String tipo, String producto,
                            int cantidad, String referencia, String responsable) {

    public static MovimientoDto de(MovimientoInventario m) {
        return new MovimientoDto(m.getIdMovimiento(), m.getFechaTexto(), m.getTipo(),
                m.getProducto().getNombre(), m.getCantidad(), m.getReferencia(),
                m.getUsuario().getNombreCompleto());
    }
}
