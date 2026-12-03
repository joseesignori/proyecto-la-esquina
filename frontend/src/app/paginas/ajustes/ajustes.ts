import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Avisos } from '../../compartido/avisos';
import { Api, mensajeDeError } from '../../nucleo/api';
import { Auth } from '../../nucleo/auth';
import { Producto } from '../../nucleo/modelos';


@Component({
  selector: 'app-ajustes',
  imports: [FormsModule, Avisos],
  templateUrl: './ajustes.html',
})
export class Ajustes {
  private readonly api = inject(Api);
  private readonly auth = inject(Auth);

  protected readonly productos = signal<Producto[]>([]);
  protected readonly idProducto = signal<number | null>(null);
  protected readonly cantidad = signal<number | null>(null);
  protected readonly motivo = signal('');
  protected readonly ok = signal('');
  protected readonly error = signal('');

  constructor() {
    this.cargarProductos();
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
    this.api.registrarAjuste(this.idProducto(), this.cantidad(), this.motivo()).subscribe({
      next: (r) => {
        this.ok.set(r.mensaje);
        this.cantidad.set(null);
        this.motivo.set('');
        this.cargarProductos();
        this.auth.refrescarAlertas();
      },
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }
}
