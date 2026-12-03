import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { Auth } from './auth';


export const errorInterceptor: HttpInterceptorFn = (peticion, siguiente) => {
  const auth = inject(Auth);
  const router = inject(Router);
  const propia = peticion.url.includes('/api/auth/') || peticion.url.endsWith('/api/sesion');
  return siguiente(peticion).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse && !propia) {
        if (error.status === 401) {
          auth.olvidarSesion();
          router.navigate(['/login']);
        } else if (error.status === 403) {
          router.navigate(['/acceso-denegado']);
        }
      }
      return throwError(() => error);
    }),
  );
};
