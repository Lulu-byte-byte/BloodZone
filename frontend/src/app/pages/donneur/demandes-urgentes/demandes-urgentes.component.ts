import { DatePipe } from '@angular/common';
import { Component, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DemandeUrgente } from '../../../core/models/modeles';
import { messageErreur } from '../../../core/outils';
import { DonneurService } from '../../../core/services/donneur.service';
import { GouttesComponent } from '../../../shared/components/gouttes/gouttes.component';

@Component({
  selector: 'bz-donneur-demandes-urgentes',
  standalone: true,
  imports: [DatePipe, RouterLink, GouttesComponent],
  templateUrl: './demandes-urgentes.component.html',
  changeDetection: ChangeDetectionStrategy.Eager,
  styleUrl: './demandes-urgentes.component.scss'
})
export class DemandesUrgentesComponent {
  demandes = signal<DemandeUrgente[] | null>(null);
  erreur = signal<string | null>(null);

  constructor() {
    inject(DonneurService).demandesUrgentes().subscribe({
      next: (l) => this.demandes.set(l),
      error: (e) => this.erreur.set(messageErreur(e))
    });
  }
}
