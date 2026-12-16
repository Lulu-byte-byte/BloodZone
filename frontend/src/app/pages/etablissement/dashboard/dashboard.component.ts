import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { EtablissementService } from '../../../core/services/etablissement.service';
import { TableauDeBordEtablissement } from '../../../core/models/modeles';

@Component({
  selector: 'bz-etablissement-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class EtablissementDashboardComponent implements OnInit {
  private etablissementService = inject(EtablissementService);

  donnees = signal<TableauDeBordEtablissement | null>(null);
  chargement = signal(true);

  ngOnInit() {
    this.etablissementService.tableauDeBord().subscribe((d) => {
      this.donnees.set(d);
      this.chargement.set(false);
    });
  }

  niveauStock(quantite: number): string {
    if (quantite < 5) return 'bz-badge--urgent';
    if (quantite < 15) return 'bz-badge--neutre';
    return 'bz-badge--confirme';
  }
}