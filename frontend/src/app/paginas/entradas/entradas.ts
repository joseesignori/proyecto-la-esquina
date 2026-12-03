import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Avisos } from '../../compartido/avisos';
import { Api, mensajeDeError } from '../../nucleo/api';
import { Auth } from '../../nucleo/auth';
import { Producto, Proveedor } from '../../nucleo/modelos';

/** Entrada por reposición: mercadería recibida de un proveedor (OE2, RN5). */
@Component({
  selector: 'app-entradas',
  imports: [FormsModule, Avisos],
  templateUrl: './entradas.html',
})
export class Entradas {
  private readonly api = inject(Api);
  private readonly auth = inject(Auth);

  protected readonly productos = signal<Producto[]>([]);
  protected readonly proveedores = signal<Proveedor[]>([]);
  protected readonly idProducto = signal<number | null>(null);
  protected readonly idProveedor = signal<number | null>(null);
  protected readonly cantidad = signal<number | null>(null);
  protected readonly ok = signal('');
  protected readonly error = signal('');

  constructor() {
    // Si se llega desde «Reponer» en las alertas, el producto ya viene elegido.
    const elegido = inject(ActivatedRoute).snapshot.queryParamMap.get('idProducto');
    if (elegido) {
      this.idProducto.set(Number(elegido));
    }
    this.cargarProductos();
    this.api.proveedores().subscribe({
      next: (lista) => this.proveedores.set(lista),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  private cargarProductos(): void {
    this.api.productosDisponibles().subscribe({
      next: (lista) => this.productos.set(lista),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  protected registrar(): void {
    this.ok.set('');
    this.error.set('');
    this.api.registrarEntrada(this.idProducto(), this.idProveedor(), this.cantidad()).subscribe({
      next: (r) => {
        this.ok.set(r.mensaje);
        this.cantidad.set(null);
        this.cargarProductos();
        this.auth.refrescarAlertas();
      },
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }
}
