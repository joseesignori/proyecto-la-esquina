import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Avisos } from '../../compartido/avisos';
import { Api, mensajeDeError } from '../../nucleo/api';
import { Auth } from '../../nucleo/auth';
import { Producto } from '../../nucleo/modelos';


@Component({
  selector: 'app-alertas',
  imports: [RouterLink, Avisos],
  templateUrl: './alertas.html',
})
export class Alertas {
  protected readonly auth = inject(Auth);
  protected readonly productos = signal<Producto[]>([]);
  protected readonly error = signal('');

  constructor() {
    inject(Api).alertas().subscribe({
      next: (lista) => this.productos.set(lista),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }
}
