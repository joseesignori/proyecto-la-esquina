import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { mensajeDeError } from '../../nucleo/api';
import { Auth } from '../../nucleo/auth';
import { Avisos } from '../../compartido/avisos';

@Component({
  selector: 'app-login',
  imports: [FormsModule, Avisos],
  templateUrl: './login.html',
})
export class Login {
  private readonly auth = inject(Auth);
  private readonly router = inject(Router);

  protected readonly usuario = signal('');
  protected readonly clave = signal('');
  protected readonly error = signal('');
  protected readonly cargando = signal(false);

  protected ingresar(): void {
    this.error.set('');
    this.cargando.set(true);
    this.auth.iniciarSesion(this.usuario().trim(), this.clave()).subscribe({
      next: () => this.router.navigate(['/ventas/nueva']),
      error: (e) => {
        this.error.set(mensajeDeError(e));
        this.cargando.set(false);
      },
    });
  }
}
