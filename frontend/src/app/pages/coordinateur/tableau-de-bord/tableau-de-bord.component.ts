import { LangueService } from '../../../core/i18n/langue.service';
import { TrPipe } from '../../../core/i18n/tr.pipe';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { GROUPES_SANGUINS, TableauDeBordCoordinateur } from '../../../core/models/modeles';
import { duree, messageErreur } from '../../../core/outils';
import { CoordinateurService } from '../../../core/services/coordinateur.service';
import { BarresMoisComponent } from '../../../shared/components/barres-mois/barres-mois.component';

@Component({
  selector: 'bz-coordinateur-tableau-de-bord',
  standalone: true,
  imports: [RouterLink, BarresMoisComponent, TrPipe],
  templateUrl: './tableau-de-bord.component.html',
  styleUrl: './tableau-de-bord.component.scss'
})
export class CoordinateurDashboardComponent {
  private l = inject(LangueService);
  groupes = GROUPES_SANGUINS;
  duree = duree;
  donnees = signal<TableauDeBordCoordinateur | null>(null);
  erreur = signal<string | null>(null);
  titre = computed(() => {
    const n = this.donnees()!.demandesUrgentesOuvertes;
    return n === 0 ? this.l.t('Aucun patient en attente') : n === 1 ? this.l.t('Une demande en cours dans le réseau')
      : this.l.t('{n} demandes en cours dans le réseau', { n });
  });

  constructor() {
    inject(CoordinateurService).tableauDeBord().subscribe({ next: (d) => this.donnees.set(d), error: (e) => this.erreur.set(messageErreur(e)) });
  }
}
