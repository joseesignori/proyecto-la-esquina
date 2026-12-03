import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { map, of } from 'rxjs';
import { Auth } from './auth';

/** Exige haber iniciado sesión; si no, redirige. */
export const sesionGuarda: CanActivateFn = () => {
  const auth = inject(Auth);
  const router = inject(Router);
  const evaluar = () => (auth.sesion() ? true : router.createUrlTree(['/login']));
  return auth.sesionCargada() ? of(evaluar()) : auth.cargarSesion().pipe(map(evaluar));
};

/** solo propietario entra (entradas, ajustes, catálogos…). */
export const propietarioGuarda: CanActivateFn = () => {
  const auth = inject(Auth);
  const router = inject(Router);
  return auth.esPropietario() ? true : router.createUrlTree(['/acceso-denegado']);
};
