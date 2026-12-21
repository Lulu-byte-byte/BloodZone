import { TrPipe } from './core/i18n/tr.pipe';
import { Component, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { SwUpdate } from '@angular/service-worker';
import { filter } from 'rxjs';
import { EtatReseauService } from './core/services/etat-reseau.service';

@Component({
  selector: 'bz-root',
  standalone: true,
  imports: [RouterOutlet, TrPipe],
  template: `
    <router-outlet></router-outlet>
    @if (miseAJour()) {
      <div class="bandeau-info" role="status">
        <p>{{ 'Une nouvelle version de BloodZone est disponible.' | tr }}</p>
        <button type="button" class="btn btn--mini" (click)="recharger()">{{ 'Mettre à jour' | tr }}</button>
      </div>
    } @else if (reseau.lent()) {
      <div class="bandeau-info" role="status">
        <span class="roue" aria-hidden="true"></span>
        <p>{{ "Connexion au serveur… Après un moment d'inactivité, il peut mettre jusqu'à une minute à répondre." | tr }}</p>
      </div>
    }
  `
})
export class AppComponent {
  reseau = inject(EtatReseauService);
  miseAJour = signal(false);

  constructor() {
    const sw = inject(SwUpdate);
    if (sw.isEnabled) {
      sw.versionUpdates.pipe(filter((e) => e.type === 'VERSION_READY')).subscribe(() => this.miseAJour.set(true));
    }
  }

  recharger() {
    document.location.reload();
  }
}
