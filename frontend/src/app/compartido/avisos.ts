import { Component, input } from '@angular/core';

/** Mensajes de confirmación, error y alertas de reposición. */
@Component({
  selector: 'app-avisos',
  template: `
    @if (ok()) {
      <div class="aviso ok">{{ ok() }}</div>
    }
    @if (error()) {
      <div class="aviso error">{{ error() }}</div>
    }
    @if (alertas().length > 0) {
      <div class="aviso alerta">
        <strong>Alerta de reposición:</strong> estos productos quedaron en o por debajo del stock mínimo.
        <ul>
          @for (a of alertas(); track a) {
            <li>{{ a }}</li>
          }
        </ul>
      </div>
    }
  `,
})
export class Avisos {
  readonly ok = input('');
  readonly error = input('');
  readonly alertas = input<string[]>([]);
}
