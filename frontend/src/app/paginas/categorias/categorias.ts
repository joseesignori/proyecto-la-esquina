import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Avisos } from '../../compartido/avisos';
import { Api, mensajeDeError } from '../../nucleo/api';
import { Categoria } from '../../nucleo/modelos';

/** Mantenimiento de categorías (solo propietario). */
@Component({
  selector: 'app-categorias',
  imports: [FormsModule, Avisos],
  templateUrl: './categorias.html',
})
export class Categorias {
  private readonly api = inject(Api);

  protected readonly categorias = signal<Categoria[]>([]);
  protected readonly nombre = signal('');
  protected readonly ok = signal('');
  protected readonly error = signal('');

  constructor() {
    this.cargar();
  }

  private cargar(): void {
    this.api.categorias().subscribe({
      next: (lista) => this.categorias.set(lista),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  protected crear(): void {
    this.ok.set('');
    this.error.set('');
    this.api.crearCategoria(this.nombre()).subscribe({
      next: () => {
        this.ok.set('Categoría creada.');
        this.nombre.set('');
        this.cargar();
      },
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }
}
