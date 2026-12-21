import { DatePipe, DecimalPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { DemandePublique, GROUPES_SANGUINS, StatistiquesPubliques } from '../../core/models/modeles';
import { AuthService } from '../../core/services/auth.service';
import { PublicService } from '../../core/services/public.service';
import { ListeDemandesComponent } from '../../shared/components/liste-demandes/liste-demandes.component';
import { ARTICLES } from '../conseils/articles';

/** Le receveur doit posséder chaque antigène du donneur (A, B et rhésus). */
function peutDonner(donneur: string, receveur: string): boolean {
  return ['A', 'B', '+'].every((antigene) => !donneur.includes(antigene) || receveur.includes(antigene));
}

@Component({
  selector: 'bz-accueil',
  standalone: true,
  imports: [DatePipe, DecimalPipe, RouterLink, ListeDemandesComponent],
  templateUrl: './accueil.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  styleUrl: './accueil.component.scss'
})
export class AccueilComponent implements OnInit {
  auth = inject(AuthService);
  private router = inject(Router);
  private publicService = inject(PublicService);

  groupes = GROUPES_SANGUINS;
  groupe = signal('O+');
  stats = signal<StatistiquesPubliques | null>(null);
  demandes = signal<DemandePublique[]>([]);
  charge = signal(false);
  articles = ARTICLES;

  donneA = computed(() => GROUPES_SANGUINS.filter((g) => peutDonner(this.groupe(), g)));
  recoitDe = computed(() => GROUPES_SANGUINS.filter((g) => peutDonner(g, this.groupe())));

  ngOnInit() {
    this.publicService.statistiques().subscribe({ next: (s) => this.stats.set(s), error: () => undefined });
    this.publicService.demandesOuvertes().subscribe({
      next: (d) => { this.demandes.set(d); this.charge.set(true); },
      error: () => this.charge.set(true)
    });
  }

  segments(d: DemandePublique): string[] {
    return Array.from({ length: d.quantiteNecessaire }, (_, i) =>
      i < d.pochesRecueillies ? 'fait' : i < d.pochesRecueillies + d.donneursAttendus ? 'attendu' : '');
  }

  ouvrir(evenement: Event, saisie: string) {
    evenement.preventDefault();
    // Accepte le code seul ou le lien entier collé
    const code = saisie.trim().split('/').pop()?.toUpperCase();
    if (code) this.router.navigate(['/d', code]);
  }
}
