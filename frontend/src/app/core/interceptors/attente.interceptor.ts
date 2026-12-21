import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { finalize } from 'rxjs';
import { EtatReseauService } from '../services/etat-reseau.service';

export const attenteInterceptor: HttpInterceptorFn = (req, next) => {
  const etat = inject(EtatReseauService);
  etat.debut();
  return next(req).pipe(finalize(() => etat.fin()));
};
