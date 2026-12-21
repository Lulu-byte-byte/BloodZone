import { TrPipe, DateLPipe } from '../../../core/i18n/tr.pipe';
import { Component, inject, signal } from '@angular/core';
import { DemandeUrgente } from '../../../core/models/modeles';
import { messageErreur } from '../../../core/outils';
import { CoordinateurService } from '../../../core/services/coordinateur.service';
import { GouttesComponent } from '../../../shared/components/gouttes/gouttes.component';

@Component({
  selector: 'bz-coordinateur-demandes',
  standalone: true,
  imports: [GouttesComponent, TrPipe, DateLPipe],
  templateUrl: './demandes.component.html'
})
export class DemandesComponent {
  demandes = signal<DemandeUrgente[] | null>(null);
  erreur = signal<string | null>(null);

  constructor() {
    inject(CoordinateurService).demandes().subscribe({ next: (l) => this.demandes.set(l), error: (e) => this.erreur.set(messageErreur(e)) });
  }
}
