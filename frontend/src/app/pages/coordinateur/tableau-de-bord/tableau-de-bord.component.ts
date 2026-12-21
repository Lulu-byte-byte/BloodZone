import { Component, computed, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { RouterLink } from '@angular/router';
import { GROUPES_SANGUINS, TableauDeBordCoordinateur } from '../../../core/models/modeles';
import { duree, messageErreur } from '../../../core/outils';
import { CoordinateurService } from '../../../core/services/coordinateur.service';
import { BarresMoisComponent } from '../../../shared/components/barres-mois/barres-mois.component';

@Component({
  selector: 'bz-coordinateur-tableau-de-bord',
  standalone: true,
  imports: [RouterLink, BarresMoisComponent],
  templateUrl: './tableau-de-bord.component.html',
  changeDetection: ChangeDetectionStrategy.Eager,
  styleUrl: './tableau-de-bord.component.scss'
})
export class CoordinateurDashboardComponent {
  groupes = GROUPES_SANGUINS;
  duree = duree;
  donnees = signal<TableauDeBordCoordinateur | null>(null);
  erreur = signal<string | null>(null);
  titre = computed(() => {
    const n = this.donnees()!.demandesUrgentesOuvertes;
    return n === 0 ? 'Aucun patient en attente' : n === 1 ? 'Une demande en cours dans le réseau' : `${n} demandes en cours dans le réseau`;
  });

  constructor() {
    inject(CoordinateurService).tableauDeBord().subscribe({ next: (d) => this.donnees.set(d), error: (e) => this.erreur.set(messageErreur(e)) });
  }
}
