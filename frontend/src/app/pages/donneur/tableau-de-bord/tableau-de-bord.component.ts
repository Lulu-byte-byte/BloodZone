import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DemandeUrgente, TableauDeBordDonneur } from '../../../core/models/modeles';
import { dateIso, heureCourte, joursEntre, messageErreur } from '../../../core/outils';
import { DonneurService } from '../../../core/services/donneur.service';

@Component({
  selector: 'bz-donneur-tableau-de-bord',
  standalone: true,
  imports: [DatePipe, RouterLink],
  templateUrl: './tableau-de-bord.component.html',
  changeDetection: ChangeDetectionStrategy.Eager,
  styleUrl: './tableau-de-bord.component.scss'
})
export class DonneurDashboardComponent implements OnInit {
  private service = inject(DonneurService);
  donnees = signal<TableauDeBordDonneur | null>(null);
  demandes = signal<DemandeUrgente[]>([]);
  erreur = signal<string | null>(null);
  heure = heureCourte;

  joursRestants = computed(() => joursEntre(dateIso(new Date()), this.donnees()?.prochaineDateEligibilite));
  avancement = computed(() => {
    const total = joursEntre(this.donnees()?.dateDernierDon, this.donnees()?.prochaineDateEligibilite);
    return total ? Math.round((1 - this.joursRestants() / total) * 100) : 0;
  });

  ngOnInit() {
    this.service.tableauDeBord().subscribe({ next: (d) => this.donnees.set(d), error: (e) => this.erreur.set(messageErreur(e)) });
    this.service.demandesUrgentes().subscribe({ next: (l) => this.demandes.set(l), error: () => undefined });
  }

  phraseDemandes(n: number): string {
    return n > 1 ? `${n} demandes correspondent à votre groupe.` : 'Une demande correspond à votre groupe.';
  }
}
