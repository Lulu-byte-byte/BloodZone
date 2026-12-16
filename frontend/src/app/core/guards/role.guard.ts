import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { Role } from '../models/modeles';

export function roleGuard(roleAutorise: Role): CanActivateFn {
  return () => {
    const auth = inject(AuthService);
    return auth.role() === roleAutorise || inject(Router).parseUrl(auth.accueilEspace());
  };
}
