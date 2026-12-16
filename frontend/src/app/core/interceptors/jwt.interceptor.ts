import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const token = auth.utilisateur()?.token;
  const requete = token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;

  return next(requete).pipe(
    catchError((erreur: HttpErrorResponse) => {
      // Un 401 sur /auth/ est un mot de passe refusé, pas une session expirée
      if (erreur.status === 401 && token && !req.url.includes('/auth/')) {
        auth.deconnecter('/connexion?session=expiree');
      }
      return throwError(() => erreur);
    })
  );
};
