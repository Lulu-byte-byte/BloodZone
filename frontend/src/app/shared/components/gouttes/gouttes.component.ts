import { LangueService } from '../../../core/i18n/langue.service';
import { Component, computed, inject, input } from '@angular/core';

/** La signature de BloodZone : une goutte par donneur nécessaire. */
@Component({
  selector: 'bz-gouttes',
  standalone: true,
  host: { '[class.rouge]': 'estRouge()' },
  template: `
    @if (total() <= 12) {
      <div class="gouttes" role="img" [attr.aria-label]="resume()" [style.--t]="taille() + 'px'">
        @for (etat of etats(); track $index) {
          <svg viewBox="0 0 40 48" aria-hidden="true">
            <path d="M20 3C20 3 5 20 5 31a15 15 0 0 0 30 0C35 20 20 3 20 3Z" [class]="etat" />
            @if (etat === 'recueillie') { <path class="coche" d="M13 31l5 5 10-10" /> }
          </svg>
        }
      </div>
    }
    @if (legende()) { <p>{{ resume() }}</p> }
  `,
  styles: [`
    .gouttes { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 8px; }
    svg { width: var(--t); height: calc(var(--t) * 1.2); }
    path { stroke-width: 3; }
    .recueillie { fill: var(--bleu); stroke: var(--bleu); }
    .attendue { fill: none; stroke: var(--bleu); }
    .manquante { fill: none; stroke: var(--rouge); stroke-dasharray: 5 4; }
    .coche { fill: none; stroke: var(--blanc); stroke-width: 4; stroke-linecap: round; stroke-linejoin: round; }
    :host(.rouge) .recueillie { fill: var(--rouge); stroke: var(--rouge); }
    :host(.rouge) .attendue { fill: #F4B6C0; stroke: var(--rouge); }
    :host(.rouge) .manquante { fill: var(--blanc); stroke: var(--rouge); stroke-dasharray: 4 4; }
    :host(.rouge) p { font-size: 13px; color: var(--gris); }
  `]
})
export class GouttesComponent {
  private l = inject(LangueService);
  total = input.required<number>();
  recueillies = input(0);
  attendus = input(0);
  taille = input(34);
  legende = input(true);
  /** Bleu dans les espaces de travail ; rouge sur les pages publiques, comme sur les maquettes. */
  teinte = input<'bleu' | 'rouge'>('bleu');
  estRouge = computed(() => this.teinte() === 'rouge');

  etats = computed(() => Array.from({ length: this.total() }, (_, i) =>
    i < this.recueillies() ? 'recueillie' : i < this.recueillies() + this.attendus() ? 'attendue' : 'manquante'));

  resume = computed(() => {
    const manquants = Math.max(0, this.total() - this.recueillies() - this.attendus());
    const faits: string[] = [];
    const t = (x: string, n?: number) => this.l.t(x, { n });
    if (this.recueillies()) faits.push(this.recueillies() > 1 ? t('{n} dons faits', this.recueillies()) : t('1 don fait'));
    if (this.attendus()) faits.push(this.attendus() > 1 ? t('{n} donneurs attendus', this.attendus()) : t('1 donneur attendu'));
    faits.push(manquants ? (manquants > 1 ? t('il manque {n} donneurs', manquants) : t('il manque 1 donneur')) : t('plus personne ne manque'));
    const texte = faits.join(', ');
    return texte[0].toUpperCase() + texte.slice(1);
  });
}
