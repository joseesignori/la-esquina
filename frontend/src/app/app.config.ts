import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { errorInterceptor } from './nucleo/errores';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    // HttpClient envía solo la cookie XSRF-TOKEN en la cabecera X-XSRF-TOKEN (protección CSRF)
    provideHttpClient(withInterceptors([errorInterceptor])),
  ],
};
