import { TrPipe, DateLPipe } from '../../../core/i18n/tr.pipe';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DemandeUrgente } from '../../../core/models/modeles';
import { messageErreur } from '../../../core/outils';
import { DonneurService } from '../../../core/services/donneur.service';
import { GouttesComponent } from '../../../shared/components/gouttes/gouttes.component';

@Component({
  selector: 'bz-donneur-demandes-urgentes',
  standalone: true,
  imports: [RouterLink, GouttesComponent, TrPipe, DateLPipe],
  templateUrl: './demandes-urgentes.component.html',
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
