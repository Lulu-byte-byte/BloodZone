import { DatePipe } from '@angular/common';
import { Component, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Don } from '../../../core/models/modeles';
import { messageErreur } from '../../../core/outils';
import { DonneurService } from '../../../core/services/donneur.service';

@Component({
  selector: 'bz-donneur-historique',
  standalone: true,
  imports: [DatePipe, RouterLink],
  changeDetection: ChangeDetectionStrategy.Eager,
  templateUrl: './historique.component.html'
})
export class HistoriqueComponent {
  dons = signal<Don[] | null>(null);
  erreur = signal<string | null>(null);

  constructor() {
    inject(DonneurService).dons().subscribe({ next: (l) => this.dons.set(l), error: (e) => this.erreur.set(messageErreur(e)) });
  }
}
