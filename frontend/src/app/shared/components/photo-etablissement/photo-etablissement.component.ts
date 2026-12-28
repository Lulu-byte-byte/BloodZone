import { TrPipe } from '../../../core/i18n/tr.pipe';
import { ChangeDetectionStrategy, Component, computed, inject, input } from '@angular/core';
import { PublicService } from '../../../core/services/public.service';

/** La vraie photo de l'établissement, approuvée par un coordinateur ; à défaut, un dessin sobre de bâtiment. */
@Component({
  selector: 'bz-photo-etablissement',
  standalone: true,
  imports: [TrPipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (src(); as s) {
      <img [src]="s" [alt]="('Entrée de' | tr) + ' ' + nom()" loading="lazy" width="1280" height="960" [style.aspect-ratio]="ratio()">
    } @else {
      <div class="vide" [style.aspect-ratio]="ratio()" role="img" [attr.aria-label]="nom()">
        <svg viewBox="0 0 120 80" aria-hidden="true">
          <rect x="20" y="22" width="80" height="50" rx="3" fill="#FFFFFF" stroke="#9DB7DC" stroke-width="2"/>
          <rect x="48" y="10" width="24" height="16" rx="2" fill="#FFFFFF" stroke="#9DB7DC" stroke-width="2"/>
          <path d="M60 13v10M55 18h10" stroke="#C8102E" stroke-width="2.5" stroke-linecap="round"/>
          <g fill="#D6E3F5"><rect x="28" y="32" width="12" height="10" rx="1"/><rect x="44" y="32" width="12" height="10" rx="1"/><rect x="64" y="32" width="12" height="10" rx="1"/><rect x="80" y="32" width="12" height="10" rx="1"/></g>
          <rect x="52" y="50" width="16" height="22" rx="1" fill="#D6E3F5"/>
          <path d="M8 72h104" stroke="#9DB7DC" stroke-width="2" stroke-linecap="round"/>
        </svg>
      </div>
    }
  `,
  styles: `
    :host { display: block; }
    img, .vide { display: block; width: 100%; object-fit: cover; background: var(--fond-bleu); }
    .vide { display: grid; place-items: center; }
    .vide svg { width: 34%; max-width: 150px; }
  `
})
export class PhotoEtablissementComponent {
  private publicService = inject(PublicService);
  id = input<number | null | undefined>(null);
  version = input<string | null | undefined>(null);
  nom = input('');
  ratio = input('16 / 9');
  /** Pour l'aperçu de l'établissement : une adresse locale déjà chargée. */
  local = input<string | null>(null);

  src = computed(() => this.local() ?? (this.id() && this.version() ? this.publicService.photoEtablissement(this.id()!, this.version()!) : null));
}
