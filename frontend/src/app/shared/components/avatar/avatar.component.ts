import { Component, computed, input, ChangeDetectionStrategy } from '@angular/core';

@Component({
  selector: 'bz-avatar',
  standalone: true,
  template: `
    @if (photo()) { <img [src]="photo()" alt=""> } @else { <span aria-hidden="true">{{ initiales() }}</span> }
  `,
  changeDetection: ChangeDetectionStrategy.Eager,
  styles: [`
    :host { display: inline-flex; width: var(--t, 38px); height: var(--t, 38px); flex: none; border-radius: 50%; overflow: hidden; background: var(--bleu); color: var(--blanc); }
    img { width: 100%; height: 100%; object-fit: cover; }
    span { margin: auto; font-weight: 700; font-size: calc(var(--t, 38px) * .4); }
  `]
})
export class AvatarComponent {
  nom = input('');
  photo = input<string | null>(null);
  initiales = computed(() => this.nom().trim().split(/\s+/).slice(0, 2).map((m) => m[0]?.toUpperCase() ?? '').join('') || '?');
}
