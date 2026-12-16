import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const authGuard: CanActivateFn = (_route, etat) => {
  const auth = inject(AuthService);
  if (auth.estConnecte()) return true;
  auth.retenirRetour(etat.url);
  return inject(Router).parseUrl('/connexion');
};
