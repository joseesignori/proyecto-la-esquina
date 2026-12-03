import { Component, inject, signal } from '@angular/core';
import { Avisos } from '../../compartido/avisos';
import { Api, mensajeDeError } from '../../nucleo/api';
import { Movimiento } from '../../nucleo/modelos';


@Component({
  selector: 'app-movimientos',
  imports: [Avisos],
  templateUrl: './movimientos.html',
})
export class Movimientos {
  protected readonly movimientos = signal<Movimiento[]>([]);
  protected readonly error = signal('');

  constructor() {
    inject(Api).movimientos().subscribe({
      next: (lista) => this.movimientos.set(lista),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }
}
