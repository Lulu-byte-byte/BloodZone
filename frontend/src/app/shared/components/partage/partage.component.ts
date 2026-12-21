import { LangueService } from '../../../core/i18n/langue.service';
import { TrPipe } from '../../../core/i18n/tr.pipe';
import { DatePipe } from '@angular/common';
import { Component, computed, inject, input, signal } from '@angular/core';

interface DemandePartageable {
  groupeSanguinRecherche: string;
  groupesCompatibles: string[];
  donneursManquants: number;
  nomEtablissement: string;
  villeEtablissement: string | null;
  dateLimite: string;
}

@Component({
  selector: 'bz-partage',
  standalone: true,
  imports: [TrPipe],
  providers: [DatePipe],
  template: `
    <div class="actions">
      <a class="btn" [class.btn--agir]="principal()" [href]="whatsapp()" target="_blank" rel="noopener">{{ 'Partager sur WhatsApp' | tr }}</a>
      <button type="button" class="btn" (click)="copier()">{{ copie() ? ('Lien copié' | tr) : ('Copier le lien' | tr) }}</button>
    </div>
    @if (echec()) { <p class="petit">{{ 'Copiez ce lien :' | tr }} <strong>{{ lien() }}</strong></p> }
  `
})
export class PartageComponent {
  private dates = inject(DatePipe);
  private l = inject(LangueService);

  demande = input.required<DemandePartageable>();
  code = input.required<string>();
  principal = input(true);
  copie = signal(false);
  echec = signal(false);

  lien = computed(() => `${location.origin}/d/${this.code()}`);

  whatsapp = computed(() => {
    const d = this.demande();
    const en = this.l.langue() === 'en';
    const date = en ? this.dates.transform(d.dateLimite, "EEEE d MMMM 'at' h:mm a", undefined, 'en-US')
      : this.dates.transform(d.dateLimite, "EEEE d MMMM 'à' H'h'mm");
    const texte = this.l.t(d.donneursManquants > 1
        ? 'Un patient {groupe} a besoin de {n} donneurs de sang à {lieu}, avant {date}.'
        : 'Un patient {groupe} a besoin de {n} donneur de sang à {lieu}, avant {date}.',
      { groupe: d.groupeSanguinRecherche, n: d.donneursManquants, lieu: d.nomEtablissement + (d.villeEtablissement ? ', ' + d.villeEtablissement : ''), date })
      + '\n' + this.l.t('Groupes qui peuvent aider : {groupes}.', { groupes: d.groupesCompatibles.join(', ') })
      + '\n' + this.l.t("Demande vérifiée par l'hôpital : {lien}", { lien: this.lien() });
    return `https://wa.me/?text=${encodeURIComponent(texte)}`;
  });

  async copier() {
    try {
      await navigator.clipboard.writeText(this.lien());
      this.copie.set(true);
      setTimeout(() => this.copie.set(false), 2500);
    } catch {
      this.echec.set(true);
    }
  }
}
