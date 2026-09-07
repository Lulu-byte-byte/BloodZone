import { Component, OnInit, signal } from '@angular/core';
import { CommonModule, KeyValuePipe } from '@angular/common';
import { CoordinateurService } from '../../../core/services/coordinateur.service';
import { TableauDeBordCoordinateur } from '../../../core/models/modeles';

@Component({
  selector: 'bz-coordinateur-dashboard',
  standalone: true,
  imports: [CommonModule, KeyValuePipe],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class CoordinateurDashboardComponent implements OnInit {
  donnees = signal<TableauDeBordCoordinateur | null>(null);
  chargement = signal(true);

  constructor(private coordinateurService: CoordinateurService) {}

  ngOnInit() {
    this.coordinateurService.tableauDeBord().subscribe((d) => {
      this.donnees.set(d);
      this.chargement.set(false);
    });
  }

  maxRepartition(): number {
    const valeurs = Object.values(this.donnees()?.repartitionParGroupeSanguin ?? {});
    return Math.max(1, ...valeurs);
  }
}
