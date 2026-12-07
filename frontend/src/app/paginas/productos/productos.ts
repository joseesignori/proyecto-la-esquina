import { DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Avisos } from '../../compartido/avisos';
import { Api, mensajeDeError } from '../../nucleo/api';
import { Auth } from '../../nucleo/auth';
import { Producto } from '../../nucleo/modelos';
import { FotoProducto } from '../../compartido/foto-producto';


@Component({
  selector: 'app-productos',
  imports: [FormsModule, RouterLink, DecimalPipe, Avisos, FotoProducto],
  templateUrl: './productos.html',
})
export class Productos {
  private readonly api = inject(Api);
  protected readonly auth = inject(Auth);

  protected readonly productos = signal<Producto[]>([]);
  protected readonly texto = signal('');
  protected readonly ok = signal('');
  protected readonly error = signal('');

  constructor() {
    this.buscar();
  }

  protected buscar(): void {
    this.api.productos(this.texto()).subscribe({
      next: (lista) => this.productos.set(lista),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  protected cambiarEstado(p: Producto): void {
    this.ok.set('');
    this.error.set('');
    this.api.cambiarEstado(p.idProducto).subscribe({
      next: () => {
        this.ok.set('Estado del producto actualizado.');
        this.buscar();
      },
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }
}
