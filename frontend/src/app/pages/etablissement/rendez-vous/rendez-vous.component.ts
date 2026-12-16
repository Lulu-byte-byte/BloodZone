import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { EtablissementService } from '../../../core/services/etablissement.service';
import { RendezVous } from '../../../core/models/modeles';

@Component({
  selector: 'bz-etablissement-rendez-vous',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './rendez-vous.component.html',
  styleUrl: './rendez-vous.component.scss'
})
export class RendezVousComponent implements OnInit {
  private etablissementService = inject(EtablissementService);

  rendezVous = signal<RendezVous[]>([]);
  chargement = signal(true);
  quantitesSaisies: Record<number, number> = {};
  actionEnCoursId = signal<number | null>(null);
  erreur = signal<string | null>(null);

  ngOnInit() {
    this.charger();
  }

  charger() {
    this.chargement.set(true);
    this.etablissementService.rendezVous().subscribe((liste) => {
      this.rendezVous.set(liste);
      liste.forEach((r) => (this.quantitesSaisies[r.id] = 450));
      this.chargement.set(false);
    });
  }

  confirmer(rdv: RendezVous) {
    this.actionEnCoursId.set(rdv.id);
    this.etablissementService.confirmerRendezVous(rdv.id, 'CONFIRME').subscribe({
      next: (mis) => {
        this.rendezVous.update((liste) => liste.map((r) => (r.id === mis.id ? mis : r)));
        this.actionEnCoursId.set(null);
      },
      error: () => this.actionEnCoursId.set(null)
    });
  }

  enregistrerDon(rdv: RendezVous) {
    this.erreur.set(null);
    this.actionEnCoursId.set(rdv.id);
    const quantite = this.quantitesSaisies[rdv.id] ?? 450;
    this.etablissementService.enregistrerDon(rdv.id, quantite).subscribe({
      next: () => {
        this.rendezVous.update((liste) => liste.map((r) => (r.id === rdv.id ? { ...r, statut: 'EFFECTUE' } : r)));
        this.actionEnCoursId.set(null);
      },
      error: (err) => {
        this.actionEnCoursId.set(null);
        this.erreur.set(err?.error?.message ?? 'Impossible d\'enregistrer ce don');
      }
    });
  }

  classeStatut(statut: string): string {
    switch (statut) {
      case 'PLANIFIE': return 'bz-badge--neutre';
      case 'CONFIRME': return 'bz-badge--confirme';
      case 'EFFECTUE': return 'bz-badge--marine';
      default: return 'bz-badge--inactif';
    }
  }
}