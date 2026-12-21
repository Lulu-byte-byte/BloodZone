import { LangueService } from '../../../core/i18n/langue.service';
import { TrPipe, DateLPipe } from '../../../core/i18n/tr.pipe';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DemandeUrgente, TableauDeBordDonneur } from '../../../core/models/modeles';
import { dateIso, heureCourte, joursEntre, messageErreur } from '../../../core/outils';
import { DonneurService } from '../../../core/services/donneur.service';

@Component({
  selector: 'bz-donneur-tableau-de-bord',
  standalone: true,
  imports: [RouterLink, TrPipe, DateLPipe],
  templateUrl: './tableau-de-bord.component.html',
  styleUrl: './tableau-de-bord.component.scss'
})
export class DonneurDashboardComponent implements OnInit {
  private service = inject(DonneurService);
  private l = inject(LangueService);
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
    return n > 1 ? this.l.t('{n} demandes correspondent à votre groupe.', { n }) : this.l.t('Une demande correspond à votre groupe.');
  }
}
