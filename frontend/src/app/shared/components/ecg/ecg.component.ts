import { ChangeDetectionStrategy, Component, input } from '@angular/core';

/** Le battement de cœur de BloodZone : une ligne d'électrocardiogramme qui se trace en continu. */
@Component({
  selector: 'bz-ecg',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <svg viewBox="0 0 1200 120" preserveAspectRatio="none" aria-hidden="true" [style.height.px]="hauteur()">
      <path d="M0 60 L470 60 L492 60 L506 28 L522 98 L542 8 L560 112 L576 60 L1200 60" [attr.stroke]="couleur()" [attr.stroke-width]="epaisseur()" />
    </svg>
  `,
  styles: `
    :host { display: block; }
    svg { display: block; width: 100%; }
    path { fill: none; stroke-linejoin: round; vector-effect: non-scaling-stroke; stroke-dasharray: 1400; animation: trace 4.5s linear infinite; }
    @keyframes trace { from { stroke-dashoffset: 1400; } to { stroke-dashoffset: 0; } }
    @media (prefers-reduced-motion: reduce) { path { animation: none; stroke-dasharray: none; } }
  `
})
export class EcgComponent {
  couleur = input('#C8102E');
  hauteur = input(90);
  epaisseur = input(2.5);
}
