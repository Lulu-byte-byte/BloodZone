import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DemandePublique } from '../../../core/models/modeles';
import { pluriel } from '../../../core/outils';
import { GouttesComponent } from '../gouttes/gouttes.component';

const URGENCES: Record<string, string> = { ELEVEE: 'Urgent', MOYENNE: 'Sous quelques jours', FAIBLE: 'Sans urgence' };

/** Cartes des demandes ouvertes, telles que les renvoie /api/public/demandes. */
@Component({
  selector: 'bz-liste-demandes',
  standalone: true,
  imports: [DatePipe, RouterLink, GouttesComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (demandes().length) {
      <div class="cartes-demandes">
        @for (d of demandes(); track d.id) {
          <article>
            <div class="haut">
              <span class="groupe" [attr.aria-label]="'Groupe ' + d.groupeSanguinRecherche">{{ d.groupeSanguinRecherche }}</span>
              <span class="urgence" [class.forte]="d.niveauUrgence === 'ELEVEE'">{{ urgence(d.niveauUrgence) }}</span>
            </div>
            <h3>{{ d.nomEtablissement }}</h3>
            <p>{{ d.villeEtablissement ? d.villeEtablissement + ' · ' : '' }}avant le {{ d.dateLimite | date: 'd MMMM' }}</p>
            <bz-gouttes [total]="d.quantiteNecessaire" [recueillies]="d.pochesRecueillies" [attendus]="d.donneursAttendus" [taille]="24" [legende]="false" />
            <p class="compte"><b class="rouge">{{ manque(d.donneursManquants) }}</b></p>
            <a class="btn btn--agir" [routerLink]="['/d', d.code]">Je peux aider</a>
          </article>
        }
      </div>
    } @else if (charge()) {
      <p class="vide">Aucune demande ouverte en ce moment. Inscrivez-vous comme donneur pour être prévenu de la prochaine.</p>
    } @else {
      <p role="status">Chargement…</p>
    }
  `,
  styles: `
    .cartes-demandes { display: grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr)); gap: 20px; }
    article { display: flex; flex-direction: column; gap: 10px; padding: 22px; border: 1px solid var(--filet); border-radius: 6px; }
    .haut { display: flex; justify-content: space-between; align-items: center; gap: 10px; }
    .groupe { font-size: 30px; font-weight: 800; color: var(--rouge); }
    .urgence { padding: 3px 10px; border: 1px solid var(--marine); border-radius: 4px; font-size: 15px; font-weight: 700; }
    .urgence.forte { background: var(--marine); color: var(--blanc); }
    .btn { margin-top: auto; }
    .vide { max-width: 60ch; }
  `
})
export class ListeDemandesComponent {
  demandes = input<DemandePublique[]>([]);
  /** Vrai une fois la réponse reçue, même vide. */
  charge = input(false);

  urgence(niveau: string) {
    return URGENCES[niveau] ?? niveau;
  }

  manque(n: number) {
    return pluriel(n, 'donneur manque', 'donneurs manquent');
  }
}
