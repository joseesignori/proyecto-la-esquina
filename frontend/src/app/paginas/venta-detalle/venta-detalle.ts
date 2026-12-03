import { DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Avisos } from '../../compartido/avisos';
import { Api, mensajeDeError } from '../../nucleo/api';
import { Venta } from '../../nucleo/modelos';


@Component({
  selector: 'app-venta-detalle',
  imports: [DecimalPipe, RouterLink, Avisos],
  templateUrl: './venta-detalle.html',
})
export class VentaDetalle {
  private readonly api = inject(Api);

  protected readonly venta = signal<Venta | null>(null);
  protected readonly ok = signal('');
  protected readonly error = signal('');
  protected readonly alertas = signal<string[]>([]);

  constructor() {
    // Mensajes que dejó la pantalla de venta al confirmar (se pierden al recargar).
    const estado = history.state as { ok?: string; alertas?: string[] } | null;
    this.ok.set(estado?.ok ?? '');
    this.alertas.set(estado?.alertas ?? []);

    const id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));
    this.api.venta(id).subscribe({
      next: (v) => this.venta.set(v),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }
}
