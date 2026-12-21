import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { RendezVous, TableauDeBordEtablissement } from '../../../core/models/modeles';
import { dateIso, heureCourte, messageErreur, pluriel } from '../../../core/outils';
import { EtablissementService } from '../../../core/services/etablissement.service';
import { BarresMoisComponent } from '../../../shared/components/barres-mois/barres-mois.component';

@Component({
  selector: 'bz-etablissement-tableau-de-bord',
  standalone: true,
  imports: [RouterLink, BarresMoisComponent],
  templateUrl: './tableau-de-bord.component.html',
  styleUrl: './tableau-de-bord.component.scss'
})
export class EtablissementDashboardComponent implements OnInit {
  private service = inject(EtablissementService);
  donnees = signal<TableauDeBordEtablissement | null>(null);
  jour = signal<RendezVous[]>([]);
  erreur = signal<string | null>(null);
  heure = heureCourte;

  titre = computed(() => {
    const n = this.jour().filter((r) => r.statut !== 'EFFECTUE').length;
    return n === 0 ? "Aucun donneur à recevoir aujourd'hui" : `${pluriel(n, 'donneur')} à recevoir aujourd'hui`;
  });
  phraseStock = computed(() => {
    const d = this.donnees()!;
    if (d.stocks.every((s) => !s.dateMiseAJour)) return "Vous n'avez pas encore saisi votre stock.";
    return `${pluriel(d.stockTotal, 'poche')} en tout.` + (d.groupesEnRupture.length ? ` Moins de 5 poches : ${d.groupesEnRupture.join(', ')}.` : '');
  });

  ngOnInit() {
    this.service.tableauDeBord().subscribe({ next: (d) => this.donnees.set(d), error: (e) => this.erreur.set(messageErreur(e)) });
    const aujourdhui = dateIso(new Date());
    this.service.rendezVous().subscribe({
      next: (l) => this.jour.set(l.filter((r) => r.dateRendezVous === aujourdhui && ['PLANIFIE', 'CONFIRME', 'EFFECTUE'].includes(r.statut))
        .sort((a, b) => a.creneauHoraire.localeCompare(b.creneauHoraire))),
      error: () => undefined
    });
  }

  /** Longueur de l'arc d'une jauge circulaire de rayon 26. */
  arc(poches: number): string {
    const tour = 2 * Math.PI * 26;
    return `${Math.max(poches ? 3 : 0, this.part(poches) / 100 * tour).toFixed(1)} ${tour.toFixed(1)}`;
  }

  part(poches: number): number {
    const max = Math.max(10, ...this.donnees()!.stocks.map((s) => s.quantitePoches));
    return (poches / max) * 100;
  }
}
