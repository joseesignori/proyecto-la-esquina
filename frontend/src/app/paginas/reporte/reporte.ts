import { DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Avisos } from '../../compartido/avisos';
import { Api, mensajeDeError } from '../../nucleo/api';
import { Reporte } from '../../nucleo/modelos';


@Component({
  selector: 'app-reporte',
  imports: [FormsModule, RouterLink, DecimalPipe, Avisos],
  templateUrl: './reporte.html',
})
export class ReporteDiario {
  private readonly api = inject(Api);

  protected readonly fecha = signal('');
  protected readonly reporte = signal<Reporte | null>(null);
  protected readonly error = signal('');

  constructor() {
    this.ver();
  }

  /** Sin fecha, el servidor entrega el reporte de hoy y devuelve esa fecha. */
  protected ver(): void {
    this.error.set('');
    this.api.reporteDiario(this.fecha()).subscribe({
      next: (r) => {
        this.reporte.set(r);
        this.fecha.set(r.fecha);
      },
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }
}
