import { LangueService } from '../../../core/i18n/langue.service';
import { TrPipe, DateLPipe } from '../../../core/i18n/tr.pipe';
import { ChangeDetectionStrategy, Component, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DemandePublique } from '../../../core/models/modeles';

const URGENCES: Record<string, string> = { ELEVEE: 'Urgent', MOYENNE: 'Sous quelques jours', FAIBLE: 'Sans urgence' };

/** Cartes des demandes ouvertes, telles que les renvoie /api/public/demandes. */
@Component({
  selector: 'bz-liste-demandes',
  standalone: true,
  imports: [RouterLink, TrPipe, DateLPipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (demandes().length) {
      <ul class="lignes">
        @for (d of demandes(); track d.id) {
          <li>
            <span class="groupe" [attr.aria-label]="('Groupe ' | tr) + d.groupeSanguinRecherche">{{ d.groupeSanguinRecherche }}</span>
            <span class="qui"><b>{{ d.nomEtablissement }}</b><span>{{ d.villeEtablissement ? d.villeEtablissement + ' · ' : '' }}{{ 'avant le' | tr }} {{ d.dateLimite | dateL: 'd MMMM' }}</span></span>
            <span class="avancee">
              <span class="segments" aria-hidden="true">@for (s of segments(d); track $index) { <span [class]="s"></span> }</span>
              <span class="detail"><b class="rouge">{{ manque(d.donneursManquants) }}</b> · {{ d.pochesRecueillies + d.donneursAttendus }} {{ 'sur' | tr }} {{ d.quantiteNecessaire }}</span>
            </span>
            <span class="etiquette" [class.forte]="d.niveauUrgence === 'ELEVEE'">{{ urgence(d.niveauUrgence) }}</span>
            <a class="btn btn--mini" [routerLink]="['/d', d.code]">{{ 'Je peux aider' | tr }}</a>
          </li>
        }
      </ul>
    } @else if (charge()) {
      <p class="vide">{{ 'Aucune demande ouverte en ce moment. Inscrivez-vous comme donneur pour être prévenu de la prochaine.' | tr }}</p>
    } @else {
      <ul class="lignes" aria-busy="true">
        <li class="sr" role="status">{{ 'Chargement des demandes…' | tr }}</li>
        @for (i of [1, 2, 3]; track i) {
          <li aria-hidden="true">
            <span class="squelette" style="width: 40px; height: 40px; border-radius: 8px"></span>
            <span class="qui"><span class="squelette" style="width: 60%; height: 14px"></span><span class="squelette" style="width: 40%; height: 12px; margin-top: 8px"></span></span>
            <span class="avancee"><span class="squelette" style="width: 100%; height: 6px"></span><span class="squelette" style="width: 50%; height: 12px; margin-top: 10px"></span></span>
            <span class="squelette" style="width: 90px; height: 22px"></span>
            <span class="squelette" style="width: 110px; height: 36px; border-radius: 8px"></span>
          </li>
        }
      </ul>
    }
  `,
  styles: `
    .lignes { border-radius: 12px; background: var(--blanc); box-shadow: var(--ombre); overflow: hidden; }
    li { display: grid; grid-template-columns: 40px minmax(0, 1.3fr) minmax(0, 1fr) 150px auto; gap: 16px; align-items: center; padding: 14px 18px; }
    li:nth-child(even) { background: var(--fond); }
    .groupe { width: 40px; height: 40px; display: grid; place-items: center; border-radius: 8px; background: var(--fond-rouge); color: var(--rouge); font-size: 14px; }
    .qui { display: flex; flex-direction: column; min-width: 0; line-height: 1.35; }
    .qui b { font-weight: 600; }
    .qui span { font-size: 13px; color: var(--gris); }
    .segments { display: flex; gap: 3px; }
    .segments span { flex: 1; height: 6px; border-radius: 3px; background: #E8EBF1; }
    .segments .fait { background: var(--bleu); }
    .segments .attendu { background: rgb(23 102 194 / .45); }
    .detail { display: block; margin-top: 6px; font-size: 13px; color: var(--gris); }
    .etiquette { justify-self: start; display: inline-flex; align-items: center; height: 22px; padding: 0 8px; border-radius: 6px; background: var(--fond-2); font-size: 12px; font-weight: 600; white-space: nowrap; }
    .etiquette.forte { background: var(--fond-rouge); color: var(--rouge); }
    @media (max-width: 760px) {
      li { grid-template-columns: 40px minmax(0, 1fr); gap: 10px 12px; }
      .avancee, .etiquette, .btn { grid-column: 2; }
      .btn { justify-self: start; }
    }
  `
})
export class ListeDemandesComponent {
  private l = inject(LangueService);
  demandes = input<DemandePublique[]>([]);
  /** Vrai une fois la réponse reçue, même vide. */
  charge = input(false);

  segments(d: DemandePublique): string[] {
    return Array.from({ length: d.quantiteNecessaire }, (_, i) =>
      i < d.pochesRecueillies ? 'fait' : i < d.pochesRecueillies + d.donneursAttendus ? 'attendu' : '');
  }

  urgence(niveau: string) {
    return this.l.t(URGENCES[niveau] ?? niveau);
  }

  manque(n: number) {
    return this.l.t(n > 1 ? '{n} donneurs manquent' : '{n} donneur manque', { n });
  }
}
