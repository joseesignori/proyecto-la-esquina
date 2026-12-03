import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, catchError, map, of, tap } from 'rxjs';
import { Api } from './api';
import { Sesion } from './modelos';


@Injectable({ providedIn: 'root' })
export class Auth {
  private readonly http = inject(HttpClient);
  private readonly api = inject(Api);

  readonly sesion = signal<Sesion | null>(null);
  readonly sesionCargada = signal(false);
  readonly totalAlertas = signal(0);
  readonly esPropietario = computed(() => this.sesion()?.rol === 'PROPIETARIO');

  /** Consulta al servidor si hay una sesión abierta. */
  cargarSesion(): Observable<Sesion | null> {
    return this.http.get<Sesion>('/api/sesion').pipe(
      catchError(() => of(null)),
      tap((s) => {
        this.sesion.set(s);
        this.sesionCargada.set(true);
      }),
    );
  }

  iniciarSesion(usuario: string, clave: string): Observable<Sesion> {
    return this.http.post<Sesion>('/api/auth/login', { usuario, clave }).pipe(
      tap((s) => {
        this.sesion.set(s);
        this.sesionCargada.set(true);
      }),
    );
  }

  cerrarSesion(): Observable<void> {
    return this.http.post<void>('/api/auth/logout', {}).pipe(
      tap(() => this.olvidarSesion()),
    );
  }

  /** Borra la sesión local (por ejemplo cuando el servidor responde 401). */
  olvidarSesion(): void {
    this.sesion.set(null);
    this.sesionCargada.set(true);
    this.totalAlertas.set(0);
  }

  /** Actualiza el número que aparece en el menú junto a «Alertas». */
  refrescarAlertas(): void {
    if (!this.sesion()) {
      return;
    }
    this.api.alertas().pipe(map((lista) => lista.length)).subscribe({
      next: (total) => this.totalAlertas.set(total),
      error: () => undefined,
    });
  }
}
