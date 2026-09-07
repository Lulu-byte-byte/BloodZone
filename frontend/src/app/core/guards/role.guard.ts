import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { Role } from '../models/modeles';

export function roleGuard(roleAutorise: Role): CanActivateFn {
  return () => {
    const auth = inject(AuthService);
    const router = inject(Router);

    if (!auth.estConnecte()) {
      router.navigate(['/connexion']);
      return false;
    }
    if (auth.role() !== roleAutorise) {
      router.navigate(['/profil']);
      return false;
    }
    return true;
  };
}
