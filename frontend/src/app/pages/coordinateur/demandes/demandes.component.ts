import { DatePipe } from '@angular/common';
import { Component, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { DemandeUrgente } from '../../../core/models/modeles';
import { messageErreur } from '../../../core/outils';
import { CoordinateurService } from '../../../core/services/coordinateur.service';
import { GouttesComponent } from '../../../shared/components/gouttes/gouttes.component';

@Component({
  selector: 'bz-coordinateur-demandes',
  standalone: true,
  imports: [DatePipe, GouttesComponent],
  changeDetection: ChangeDetectionStrategy.Eager,
  templateUrl: './demandes.component.html'
})
export class DemandesComponent {
  demandes = signal<DemandeUrgente[] | null>(null);
  erreur = signal<string | null>(null);

  constructor() {
    inject(CoordinateurService).demandes().subscribe({ next: (l) => this.demandes.set(l), error: (e) => this.erreur.set(messageErreur(e)) });
  }
}
