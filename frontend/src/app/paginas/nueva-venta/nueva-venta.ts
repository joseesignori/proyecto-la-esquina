import { DecimalPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Avisos } from '../../compartido/avisos';
import { Api, mensajeDeError } from '../../nucleo/api';
import { Carrito } from '../../nucleo/carrito';
import { Producto } from '../../nucleo/modelos';
import { FotoProducto } from '../../compartido/foto-producto';


@Component({
  selector: 'app-nueva-venta',
  imports: [FormsModule, DecimalPipe, Avisos, FotoProducto],
  templateUrl: './nueva-venta.html',
})
export class NuevaVenta {
  private readonly api = inject(Api);
  private readonly router = inject(Router);
  protected readonly carrito = inject(Carrito);

  protected readonly productos = signal<Producto[]>([]);
  protected readonly idProducto = signal<number | null>(null);
  protected readonly cantidad = signal<number | null>(1);
  protected readonly error = signal('');
  protected readonly procesando = signal(false);
  protected readonly busqueda = signal('');
  protected readonly categoria = signal('');
  protected readonly categorias = computed(() => [...new Set(this.productos().map(p => p.categoria))]);
  protected readonly productosFiltrados = computed(() => {
    const texto = this.busqueda().trim().toLocaleLowerCase('es');
    return this.productos().filter(p => (!this.categoria() || p.categoria === this.categoria()) &&
      `${p.nombre} ${p.codigo}`.toLocaleLowerCase('es').includes(texto));
  });
  protected readonly unidades = computed(() => this.carrito.lineas().reduce((total, l) => total + l.cantidad, 0));

  protected seleccionar(producto: Producto): void {
    this.idProducto.set(producto.idProducto);
    this.cantidad.set(1);
  }

  constructor() {
    this.cargarProductos();
  }

  private cargarProductos(): void {
    this.api.productosDisponibles().subscribe({
      next: (lista) => this.productos.set(lista),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  /** Agrega la línea solo si el servidor confirma que el stock alcanza. */
  protected agregar(): void {
    this.error.set('');
    const id = this.idProducto();
    const cantidad = this.cantidad();
    const yaEnCarrito = id === null ? 0 : this.carrito.cantidadDe(id);
    this.api.validarLinea(id, yaEnCarrito, cantidad).subscribe({
      next: (producto) => {
        this.carrito.agregar(producto, cantidad ?? 0);
        this.idProducto.set(null);
        this.cantidad.set(1);
      },
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  protected quitar(idProducto: number): void {
    this.carrito.quitar(idProducto);
  }

  protected cancelar(): void {
    this.carrito.vaciar();
    this.error.set('');
  }

  /** Confirma la venta: el servidor guarda todo en una sola transacción (RN4). */
  protected confirmar(): void {
    this.error.set('');
    this.procesando.set(true);
    const lineas = this.carrito.lineas().map((l) => ({
      idProducto: l.producto.idProducto,
      cantidad: l.cantidad,
    }));
    this.api.confirmarVenta(lineas).subscribe({
      next: (resultado) => {
        this.carrito.vaciar();
        this.procesando.set(false);
        const alertas = resultado.productosEnAlerta.map(
          (p) => `${p.nombre} (stock ${p.stockActual}, mínimo ${p.stockMinimo})`,
        );
        this.router.navigate(['/ventas', resultado.venta.idVenta], {
          state: {
            ok: `Venta N° ${resultado.venta.idVenta} registrada. Total: S/ ${resultado.venta.total.toFixed(2)}`,
            alertas,
          },
        });
      },
      error: (e) => {
        this.error.set(mensajeDeError(e));
        this.procesando.set(false);
        this.cargarProductos(); // el stock pudo cambiar
      },
    });
  }
}
