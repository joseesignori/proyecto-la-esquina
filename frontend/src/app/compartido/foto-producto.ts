import { Component, computed, input } from '@angular/core';

/** Imágenes referenciales locales: una celda por producto inicial. */
@Component({
  selector: 'app-foto-producto',
  template: `
    @if (posicion(); as pos) {
      <span class="foto-producto" role="img" [attr.aria-label]="'Imagen referencial de ' + nombre()"
        [style.background-position]="pos"></span>
    } @else {
      <span class="foto-producto foto-sin-imagen" role="img" [attr.aria-label]="'Sin foto: ' + nombre()">
        <svg viewBox="0 0 64 64" width="44" height="44" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="m12 21 20-10 20 10v25L32 56 12 46Z"/><path d="m12 21 20 11 20-11M32 32v24M22 16l20 11"/></svg><span>Sin foto</span>
      </span>
    }
  `,
})
export class FotoProducto {
  readonly codigo = input.required<string>();
  readonly nombre = input.required<string>();
  protected readonly posicion = computed(() => {
    const codigo = this.codigo();
    if (!/^P\d{3}$/.test(codigo)) return null;
    const indice = Number(codigo.slice(1)) - 1;
    if (indice < 0 || indice > 21) return null;
    return `${(indice % 6) * 20}% ${Math.floor(indice / 6) * (100 / 3)}%`;
  });
}
