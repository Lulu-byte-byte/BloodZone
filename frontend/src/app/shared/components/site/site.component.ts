import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter, map } from 'rxjs';
import { AuthService } from '../../../core/services/auth.service';
import { PublicService } from '../../../core/services/public.service';

/** Gabarit des pages publiques : en-tête flottant, contenu et pied de page. */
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
  private router = inject(Router);
  menuOuvert = signal(false);
  annee = new Date().getFullYear();
  /** Nombre réel de demandes où il manque encore quelqu'un. */
  urgences = signal(0);

  private url = toSignal(this.router.events.pipe(
    filter((e) => e instanceof NavigationEnd),
    map((e) => (e as NavigationEnd).urlAfterRedirects)
  ), { initialValue: this.router.url });
  /** L'accueil a une grande photo sous l'en-tête. */
  surPhoto = computed(() => this.url().split(/[?#]/)[0] === '/');
  surDemandes = computed(() => this.url().startsWith('/demandes') || this.url().startsWith('/d/'));

  readonly menu = [
    { chemin: '/', libelle: 'Accueil', exact: true },
    { chemin: '/donner', libelle: 'Donner son sang', exact: false },
    { chemin: '/demandes', libelle: 'Demandes', exact: false },
    { chemin: '/hopitaux', libelle: 'Hôpitaux', exact: false },
    { chemin: '/conseils', libelle: 'Conseils', exact: false },
    { chemin: '/contact', libelle: 'Contact', exact: false }
  ];

  constructor() {
    this.router.events.pipe(filter((e) => e instanceof NavigationEnd)).subscribe(() => this.menuOuvert.set(false));
    inject(PublicService).demandesOuvertes().subscribe({ next: (d) => this.urgences.set(d.length), error: () => undefined });
  }
}
