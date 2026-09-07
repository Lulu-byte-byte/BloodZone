import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CoordinateurService } from '../../../core/services/coordinateur.service';
import { DemandeUrgente } from '../../../core/models/modeles';

@Component({
  selector: 'bz-coordinateur-demandes',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './demandes.component.html',
  styleUrl: './demandes.component.scss'
})
export class DemandesComponent implements OnInit {
  private coordinateurService = inject(CoordinateurService);

  demandes = signal<DemandeUrgente[]>([]);
  chargement = signal(true);

  ngOnInit() {
    this.coordinateurService.demandesUrgentes().subscribe((liste) => {
      this.demandes.set(liste);
      this.chargement.set(false);
    });
  }
}