import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { DonneurService } from '../../../core/services/donneur.service';
import { TableauDeBordDonneur } from '../../../core/models/modeles';

@Component({
  selector: 'bz-donneur-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DonneurDashboardComponent implements OnInit {
  donnees = signal<TableauDeBordDonneur | null>(null);
  chargement = signal(true);

  constructor(private donneurService: DonneurService) {}

  ngOnInit() {
    this.donneurService.tableauDeBord().subscribe((d) => {
      this.donnees.set(d);
      this.chargement.set(false);
    });
  }
}
