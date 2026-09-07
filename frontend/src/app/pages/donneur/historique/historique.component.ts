import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DonneurService } from '../../../core/services/donneur.service';
import { Don } from '../../../core/models/modeles';

@Component({
  selector: 'bz-donneur-historique',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './historique.component.html',
  styleUrl: './historique.component.scss'
})
export class HistoriqueComponent implements OnInit {
  private donneurService = inject(DonneurService);

  dons = signal<Don[]>([]);
  chargement = signal(true);

  ngOnInit() {
    this.donneurService.historiqueDons().subscribe((d) => {
      this.dons.set(d);
      this.chargement.set(false);
    });
  }
}