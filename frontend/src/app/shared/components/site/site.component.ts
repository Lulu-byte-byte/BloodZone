import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { AuthService } from '../../../core/services/auth.service';

/** Gabarit des pages publiques : bandeau, menu, contenu et pied de page. */
@Component({
  selector: 'bz-site',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './site.component.html',
  styleUrl: './site.component.scss'
})
export class SiteComponent {
  auth = inject(AuthService);
  menuOuvert = signal(false);
  annee = new Date().getFullYear();

  readonly menu = [
    { chemin: '/', libelle: 'Accueil', exact: true },
    { chemin: '/donner', libelle: 'Donner son sang', exact: false },
    { chemin: '/demandes', libelle: 'Demandes urgentes', exact: false },
    { chemin: '/hopitaux', libelle: 'Hôpitaux', exact: false },
    { chemin: '/conseils', libelle: 'Conseils', exact: false },
    { chemin: '/contact', libelle: 'Contact', exact: false }
  ];

  constructor() {
    inject(Router).events.pipe(filter((e) => e instanceof NavigationEnd)).subscribe(() => this.menuOuvert.set(false));
  }
}
