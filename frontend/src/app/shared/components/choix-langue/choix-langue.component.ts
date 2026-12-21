import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { LangueService } from '../../../core/i18n/langue.service';

/** Bascule entre le français et l'anglais ; le choix est retenu sur l'appareil. */
@Component({
  selector: 'bz-choix-langue',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <button type="button" class="langue" (click)="basculer()" [attr.lang]="autre()"
            [attr.aria-label]="autre() === 'en' ? 'Read in English' : 'Lire en français'">
      <svg viewBox="0 0 20 20" aria-hidden="true"><circle cx="10" cy="10" r="8"/><path d="M2 10h16M10 2c2.5 2.6 2.5 13.4 0 16M10 2c-2.5 2.6-2.5 13.4 0 16"/></svg>
      {{ autre() === 'en' ? 'English' : 'Français' }}
    </button>
  `,
  styles: `
    .langue { display: inline-flex; align-items: center; gap: 6px; min-height: 40px; padding: 0 10px; border: 0; border-radius: 8px; background: none; color: var(--gris); font-size: 14px; font-weight: 500; cursor: pointer; }
    .langue:hover { background: var(--fond-2); color: var(--marine); }
    svg { width: 16px; height: 16px; fill: none; stroke: currentColor; stroke-width: 1.4; }
    @media (pointer: coarse) { .langue { min-height: 44px; } }
  `
})
export class ChoixLangueComponent {
  private langue = inject(LangueService);
  autre = computed(() => (this.langue.langue() === 'fr' ? 'en' : 'fr'));
  basculer() {
    this.langue.choisir(this.autre());
  }
}
