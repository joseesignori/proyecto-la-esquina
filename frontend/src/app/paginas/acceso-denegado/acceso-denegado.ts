import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-acceso-denegado',
  imports: [RouterLink],
  template: `
    <main class="contenedor">
      <h1>Acceso denegado</h1>
      <p class="subtitulo">Tu rol no tiene permiso para usar esta opción.</p>
      <a class="boton" routerLink="/ventas/nueva">Volver a ventas</a>
    </main>
  `,
})
export class AccesoDenegado {}
