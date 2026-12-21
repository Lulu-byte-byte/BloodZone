import { DatePipe } from '@angular/common';
import { Component, computed, input } from '@angular/core';
import { PointMensuel } from '../../../core/models/modeles';

@Component({
  selector: 'bz-barres-mois',
  standalone: true,
  imports: [DatePipe],
  template: `
    <ol>
      @for (p of points(); track p.mois) {
        <li>
          <strong>{{ p.valeur }}</strong>
          <span class="barre" [style.height.%]="max() ? (p.valeur / max()) * 100 : 0"></span>
          <span class="mois">{{ p.mois + '-01' | date: 'MMM' }}</span>
        </li>
      }
    </ol>
  `,
  styles: [`
    ol { display: flex; gap: 12px; margin-bottom: 30px; height: 190px; }
    li { flex: 1; position: relative; display: flex; flex-direction: column; justify-content: flex-end; align-items: center; min-width: 0; }
    .barre { width: 100%; max-width: 46px; min-height: 6px; border-radius: 12px 12px 6px 6px; background: #C9D2E1; flex: 0 1 auto; max-height: calc(100% - 28px); transition: height .4s; }
    strong { font-family: var(--titres); font-size: 14px; font-weight: 800; margin-bottom: 6px; }
    li:last-child .barre { background: var(--bleu); }
    .mois { position: absolute; top: calc(100% + 6px); font-size: 13px; color: var(--gris); }
  `]
})
export class BarresMoisComponent {
  points = input.required<PointMensuel[]>();
  max = computed(() => Math.max(0, ...this.points().map((p) => p.valeur)));
}
