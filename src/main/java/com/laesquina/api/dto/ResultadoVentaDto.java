package com.laesquina.api.dto;

import java.util.List;

/** Respuesta al confirmar una venta: la venta y los productos que quedaron en alerta. */
public record ResultadoVentaDto(VentaDto venta, List<ProductoDto> productosEnAlerta) {
}
