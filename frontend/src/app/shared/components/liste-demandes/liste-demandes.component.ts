import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DemandePublique } from '../../../core/models/modeles';
import { pluriel } from '../../../core/outils';

const URGENCES: Record<string, string> = { ELEVEE: 'Urgent', MOYENNE: 'Sous quelques jours', FAIBLE: 'Sans urgence' };

/** Cartes des demandes ouvertes, telles que les renvoie /api/public/demandes. */
@Component({
  selector: 'bz-liste-demandes',
  standalone: true,
  imports: [DatePipe, RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (demandes().length) {
      <div class="cartes-demandes">
        @for (d of demandes(); track d.id) {
          <article [class.relief]="enRelief()">
            <div class="haut">
              <span class="groupe" [attr.aria-label]="'Groupe ' + d.groupeSanguinRecherche">{{ d.groupeSanguinRecherche }}</span>
              <span class="urgence" [class.forte]="d.niveauUrgence === 'ELEVEE'">{{ urgence(d.niveauUrgence) }}</span>
            </div>
            <div>
              <h3>{{ d.nomEtablissement }}</h3>
              <p class="lieu">{{ d.villeEtablissement ? d.villeEtablissement + ' · ' : '' }}avant le {{ d.dateLimite | date: 'd MMMM' }}</p>
            </div>
            <div class="avancee" role="img" [attr.aria-label]="d.pochesRecueillies + d.donneursAttendus + ' donneurs trouvés sur ' + d.quantiteNecessaire">
              @for (s of segments(d); track $index) { <span [class]="s"></span> }
            </div>
            <p class="compte"><b class="rouge">{{ manque(d.donneursManquants) }}</b> · <span class="bleu">{{ d.pochesRecueillies + d.donneursAttendus }} {{ d.pochesRecueillies + d.donneursAttendus > 1 ? 'trouvés' : 'trouvé' }}</span></p>
            <a class="btn btn--agir" [routerLink]="['/d', d.code]">Je peux aider →</a>
          </article>
        }
      </div>
    } @else if (charge()) {
      <p class="vide" [class.relief]="enRelief()">Aucune demande ouverte en ce moment. Inscrivez-vous comme donneur pour être prévenu de la prochaine.</p>
    } @else {
      <p role="status" class="vide" [class.relief]="enRelief()">Chargement…</p>
    }
  `,
  styles: `
    .cartes-demandes { display: grid; grid-template-columns: repeat(auto-fit, minmax(260px, 1fr)); gap: 20px; }
    article { display: flex; flex-direction: column; gap: 14px; padding: 24px; border-radius: 22px; background: var(--blanc); box-shadow: var(--ombre); transition: transform .2s, box-shadow .2s; }
    article:hover { transform: translateY(-6px); box-shadow: var(--ombre-forte); }
    .relief { box-shadow: 0 30px 60px -28px rgb(20 33 61 / .5); }
    .haut { display: flex; justify-content: space-between; align-items: center; gap: 10px; }
    .groupe { width: 60px; height: 60px; display: grid; place-items: center; border-radius: 16px; background: var(--rouge); color: var(--blanc); font-size: 22px; }
    .urgence { padding: 5px 12px; border-radius: 999px; background: var(--fond); font-size: 13px; font-weight: 600; }
    .urgence.forte { background: var(--rouge); color: var(--blanc); }
    h3 { font-size: 17px; }
    .lieu { margin-top: 4px; font-size: 14px; color: var(--gris); }
    .avancee { display: flex; gap: 5px; }
    .avancee span { flex: 1; height: 8px; border-radius: 4px; background: #E5E9F0; }
    .avancee .fait { background: var(--bleu); }
    .avancee .attendu { background: rgb(23 102 194 / .45); }
    .compte { font-size: 14px; }
    .btn { margin-top: auto; }
    .vide { max-width: none; }
    .vide.relief { background: var(--blanc); box-shadow: var(--ombre); }
  `
})
export class ListeDemandesComponent {
  demandes = input<DemandePublique[]>([]);
  /** Vrai une fois la réponse reçue, même vide. */
  charge = input(false);
  /** Ombre plus marquée, quand les cartes chevauchent une photo. */
  enRelief = input(false);

  segments(d: DemandePublique): string[] {
    return Array.from({ length: d.quantiteNecessaire }, (_, i) =>
      i < d.pochesRecueillies ? 'fait' : i < d.pochesRecueillies + d.donneursAttendus ? 'attendu' : '');
  }

  urgence(niveau: string) {
    return URGENCES[niveau] ?? niveau;
  }

  manque(n: number) {
    return pluriel(n, 'donneur manque', 'donneurs manquent');
  }
}
