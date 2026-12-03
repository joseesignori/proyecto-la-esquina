import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Avisos } from '../../compartido/avisos';
import { Api, mensajeDeError } from '../../nucleo/api';
import { Categoria } from '../../nucleo/modelos';


@Component({
  selector: 'app-producto-formulario',
  imports: [FormsModule, RouterLink, Avisos],
  templateUrl: './producto-formulario.html',
})
export class ProductoFormulario {
  private readonly api = inject(Api);
  private readonly router = inject(Router);

  /** null cuando se está creando un producto nuevo. */
  protected readonly id: number | null;

  protected readonly categorias = signal<Categoria[]>([]);
  protected readonly codigo = signal('');
  protected readonly nombre = signal('');
  protected readonly idCategoria = signal<number | null>(null);
  protected readonly unidadMedida = signal('');
  protected readonly precioVenta = signal<number | null>(null);
  protected readonly stockMinimo = signal<number | null>(0);
  protected readonly error = signal('');

  constructor() {
    const idRuta = inject(ActivatedRoute).snapshot.paramMap.get('id');
    this.id = idRuta === null ? null : Number(idRuta);

    this.api.categorias().subscribe({
      next: (lista) => this.categorias.set(lista),
      error: (e) => this.error.set(mensajeDeError(e)),
    });

    if (this.id !== null) {
      this.api.producto(this.id).subscribe({
        next: (p) => {
          this.codigo.set(p.codigo);
          this.nombre.set(p.nombre);
          this.idCategoria.set(p.idCategoria);
          this.unidadMedida.set(p.unidadMedida);
          this.precioVenta.set(p.precioVenta);
          this.stockMinimo.set(p.stockMinimo);
        },
        error: (e) => this.error.set(mensajeDeError(e)),
      });
    }
  }

  protected guardar(): void {
    this.error.set('');
    const datos = {
      codigo: this.codigo(),
      nombre: this.nombre(),
      idCategoria: this.idCategoria(),
      unidadMedida: this.unidadMedida(),
      precioVenta: this.precioVenta(),
      stockMinimo: this.stockMinimo(),
    };
    const peticion = this.id === null
      ? this.api.crearProducto(datos)
      : this.api.actualizarProducto(this.id, datos);
    peticion.subscribe({
      next: () => this.router.navigate(['/productos']),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }
}
