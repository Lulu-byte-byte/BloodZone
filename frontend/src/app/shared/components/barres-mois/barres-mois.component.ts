import { LangueService } from '../../../core/i18n/langue.service';
import { TrPipe, DateLPipe } from '../../../core/i18n/tr.pipe';
import { ChangeDetectionStrategy, Component, computed, inject, input } from '@angular/core';
import { PointMensuel } from '../../../core/models/modeles';

const L = 600;
const H = 170;
const MARGE = 14;

/** Dons par mois : une courbe avec ses points, le total au-dessus. */
@Component({
  selector: 'bz-barres-mois',
  standalone: true,
  imports: [TrPipe, DateLPipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <p class="total"><b>{{ total() }}</b> {{ (total() > 1 ? 'poches sur la période' : 'poche sur la période') | tr }}</p>
    <svg [attr.viewBox]="'0 0 ' + largeur + ' ' + hauteur" role="img" [attr.aria-label]="resume()">
      <polygon [attr.points]="aire()" class="aire" />
      <polyline [attr.points]="ligne()" class="ligne" />
      @for (p of coords(); track p.mois; let dernier = $last) {
        <circle [attr.cx]="p.x" [attr.cy]="p.y" [attr.r]="dernier ? 5 : 3.5" [class.dernier]="dernier" />
        <text [attr.x]="p.x" [attr.y]="p.y - 12" [attr.text-anchor]="$first ? 'start' : dernier ? 'end' : 'middle'">{{ p.valeur }}</text>
      }
    </svg>
    <ol class="mois">@for (p of points(); track p.mois) { <li>{{ p.mois + '-01' | dateL: 'MMM' }}</li> }</ol>
  `,
  styles: [`
    :host { display: block; }
    .total { font-size: 13px; color: var(--gris); }
    .total b { font-size: 24px; color: var(--marine); letter-spacing: -.02em; margin-right: 4px; }
    svg { display: block; width: 100%; height: auto; margin-top: 10px; overflow: visible; }
    .aire { fill: rgb(23 102 194 / .08); }
    .ligne { fill: none; stroke: var(--bleu); stroke-width: 2.5; stroke-linejoin: round; stroke-linecap: round; }
    circle { fill: var(--blanc); stroke: var(--bleu); stroke-width: 2; }
    circle.dernier { fill: var(--bleu); }
    text { font-size: 13px; font-weight: 600; fill: var(--marine); }
    .mois { display: flex; justify-content: space-between; margin-top: 6px; font-size: 12px; color: var(--gris); }
  `]
})
export class BarresMoisComponent {
  private l = inject(LangueService);
  points = input.required<PointMensuel[]>();
  readonly largeur = L;
  readonly hauteur = H;

  total = computed(() => this.points().reduce((t, p) => t + p.valeur, 0));
  coords = computed(() => {
    const p = this.points();
    const max = Math.max(1, ...p.map((x) => x.valeur));
    const pas = p.length > 1 ? (L - 2 * MARGE) / (p.length - 1) : 0;
    return p.map((x, i) => ({ mois: x.mois, valeur: x.valeur, x: +(MARGE + i * pas).toFixed(1), y: +(H - 8 - (x.valeur / max) * (H - 40)).toFixed(1) }));
  });
  ligne = computed(() => this.coords().map((c) => `${c.x},${c.y}`).join(' '));
  aire = computed(() => {
    const c = this.coords();
    return c.length ? `${c[0].x},${H} ${this.ligne()} ${c[c.length - 1].x},${H}` : '';
  });
  resume = computed(() => this.l.t('Dons par mois : ') + this.points().map((p) => p.valeur).join(', '));
}
