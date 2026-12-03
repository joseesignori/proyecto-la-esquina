import { Injectable, computed, signal } from '@angular/core';
import { LineaVenta, Producto } from './modelos';


@Injectable({ providedIn: 'root' })
export class Carrito {
  readonly lineas = signal<LineaVenta[]>([]);
  readonly total = computed(() =>
    this.lineas().reduce((suma, l) => suma + l.producto.precioVenta * l.cantidad, 0),
  );

  cantidadDe(idProducto: number): number {
    return this.lineas().find((l) => l.producto.idProducto === idProducto)?.cantidad ?? 0;
  }

  /** Suma la cantidad a la línea del producto (la crea si no existe)*/
  agregar(producto: Producto, cantidad: number): void {
    const actuales = this.lineas();
    const existe = actuales.some((l) => l.producto.idProducto === producto.idProducto);
    this.lineas.set(
      existe
        ? actuales.map((l) =>
            l.producto.idProducto === producto.idProducto
              ? { producto, cantidad: l.cantidad + cantidad }
              : l,
          )
        : [...actuales, { producto, cantidad }],
    );
  }

  quitar(idProducto: number): void {
    this.lineas.set(this.lineas().filter((l) => l.producto.idProducto !== idProducto));
  }

  vaciar(): void {
    this.lineas.set([]);
  }
}
