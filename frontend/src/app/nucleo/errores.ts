import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { Auth } from './auth';

/**
 * Si el servidor responde 401 (sesión vencida) lleva al ingreso; si responde
 * 403 (sin permiso) lleva a «acceso denegado». El inicio de sesión y la
 * consulta de sesión se manejan aparte.
 */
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
