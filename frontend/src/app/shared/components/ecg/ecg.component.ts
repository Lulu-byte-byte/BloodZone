import { ChangeDetectionStrategy, Component, input } from '@angular/core';

/** Le battement de cœur de BloodZone : une ligne d'électrocardiogramme qui se trace en continu. */
@Component({
  selector: 'bz-ecg',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <svg viewBox="0 0 1200 120" preserveAspectRatio="none" aria-hidden="true" [style.height.px]="hauteur()">
      <path class="ligne" [attr.d]="trace" [attr.stroke]="couleur()" [attr.stroke-width]="epaisseur()" />
      <path class="influx" [attr.d]="trace" [attr.stroke]="couleur()" [attr.stroke-width]="epaisseur() * 2" />
    </svg>
  `,
  styles: `
    :host { display: block; }
    svg { display: block; width: 100%; }
    path { fill: none; stroke-linejoin: round; stroke-linecap: round; }
    .ligne { vector-effect: non-scaling-stroke; }
    /* La ligne reste entière ; seul un influx la parcourt, comme sur un moniteur */
    .influx { stroke-dasharray: 70 1400; animation: influx 3.2s linear infinite; opacity: .9; }
    @keyframes influx { from { stroke-dashoffset: 70; } to { stroke-dashoffset: -1400; } }
    @media (prefers-reduced-motion: reduce) { .influx { display: none; } }
  `
})
export class EcgComponent {
  couleur = input('#C8102E');
  hauteur = input(90);
  epaisseur = input(2.5);
  readonly trace = 'M0 60 L470 60 L492 60 L506 28 L522 98 L542 8 L560 112 L576 60 L1200 60';
}
