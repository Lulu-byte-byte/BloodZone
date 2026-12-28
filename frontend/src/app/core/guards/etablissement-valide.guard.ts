import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { EtablissementService } from '../services/etablissement.service';

/** Tant que le coordinateur n'a pas validé le dossier, l'établissement ne voit que son dossier et sa fiche. */
export const etablissementValideGuard: CanActivateFn = () => {
  const router = inject(Router);
  return inject(EtablissementService).dossier().pipe(
    map((d) => d.statutValidation === 'VALIDE' || router.parseUrl('/etablissement/dossier')),
    // Sans réponse du serveur, la page elle-même affichera l'erreur
    catchError(() => of(true))
  );
};
