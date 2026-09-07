import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { DonneurService } from '../../../core/services/donneur.service';
import { DemandeUrgente } from '../../../core/models/modeles';

@Component({
  selector: 'bz-demandes-urgentes',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './demandes-urgentes.component.html',
  styleUrl: './demandes-urgentes.component.scss'
})
export class DemandesUrgentesComponent implements OnInit {
  demandes = signal<DemandeUrgente[]>([]);
  chargement = signal(true);

  constructor(private donneurService: DonneurService, private router: Router) {}

  ngOnInit() {
    this.donneurService.demandesUrgentes().subscribe((d) => {
      this.demandes.set(d);
      this.chargement.set(false);
    });
  }

  classeBadgeUrgence(niveau: string): string {
    switch (niveau) {
      case 'ELEVEE': return 'bz-badge--rouge';
      case 'MOYENNE': return 'bz-badge--ambre';
      default: return 'bz-badge--sarcelle';
    }
  }

  prendreRendezVous(demande: DemandeUrgente) {
    this.router.navigate(['/donneur/rendez-vous'], {
      queryParams: { demandeUrgenteId: demande.id, profilEtablissementId: demande.profilEtablissementId }
    });
  }
}
