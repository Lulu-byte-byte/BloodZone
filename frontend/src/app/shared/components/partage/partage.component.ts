import { DatePipe } from '@angular/common';
import { Component, computed, inject, input, signal, ChangeDetectionStrategy } from '@angular/core';
import { pluriel } from '../../../core/outils';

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
  providers: [DatePipe],
  changeDetection: ChangeDetectionStrategy.Eager,
  template: `
    <div class="actions">
      <a class="btn" [class.btn--agir]="principal()" [href]="whatsapp()" target="_blank" rel="noopener">Partager sur WhatsApp</a>
      <button type="button" class="btn" (click)="copier()">{{ copie() ? 'Lien copié' : 'Copier le lien' }}</button>
    </div>
    @if (echec()) { <p class="petit">Copiez ce lien : <strong>{{ lien() }}</strong></p> }
  `
})
export class PartageComponent {
  private dates = inject(DatePipe);

  demande = input.required<DemandePartageable>();
  code = input.required<string>();
  principal = input(true);
  copie = signal(false);
  echec = signal(false);

  lien = computed(() => `${location.origin}/d/${this.code()}`);

  whatsapp = computed(() => {
    const d = this.demande();
    const texte = `Un patient ${d.groupeSanguinRecherche} a besoin de ${pluriel(d.donneursManquants, 'donneur')} de sang à ${d.nomEtablissement}`
      + `${d.villeEtablissement ? ', ' + d.villeEtablissement : ''}, avant ${this.dates.transform(d.dateLimite, "EEEE d MMMM 'à' H'h'mm")}.\n`
      + `Groupes qui peuvent aider : ${d.groupesCompatibles.join(', ')}.\nDemande vérifiée par l'hôpital : ${this.lien()}`;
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
