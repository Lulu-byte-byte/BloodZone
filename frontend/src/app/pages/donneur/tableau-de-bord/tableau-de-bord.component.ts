import { LangueService } from '../../../core/i18n/langue.service';
import { TrPipe, DateLPipe } from '../../../core/i18n/tr.pipe';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DemandeUrgente, Don, TableauDeBordDonneur } from '../../../core/models/modeles';
import { AuthService } from '../../../core/services/auth.service';
import { EcgComponent } from '../../../shared/components/ecg/ecg.component';
import { dateIso, heureCourte, joursEntre, messageErreur } from '../../../core/outils';
import { DonneurService } from '../../../core/services/donneur.service';

@Component({
  selector: 'bz-donneur-tableau-de-bord',
  standalone: true,
  imports: [RouterLink, TrPipe, DateLPipe, EcgComponent],
  templateUrl: './tableau-de-bord.component.html',
  styleUrl: './tableau-de-bord.component.scss'
})
export class DonneurDashboardComponent implements OnInit {
  private service = inject(DonneurService);
  private l = inject(LangueService);
  donnees = signal<TableauDeBordDonneur | null>(null);
  demandes = signal<DemandeUrgente[]>([]);
  erreur = signal<string | null>(null);
  dons = signal<Don[]>([]);
  aujourdhui = new Date();
  private auth = inject(AuthService);
  prenom = computed(() => (this.auth.utilisateur()?.nom ?? '').trim().split(/\s+/)[0] ?? '');
  dernierDon = computed(() => [...this.dons()].sort((a, b) => b.dateDon.localeCompare(a.dateDon))[0] ?? null);
  heure = heureCourte;

  joursRestants = computed(() => joursEntre(dateIso(new Date()), this.donnees()?.prochaineDateEligibilite));
  avancement = computed(() => {
    const total = joursEntre(this.donnees()?.dateDernierDon, this.donnees()?.prochaineDateEligibilite);
    return total ? Math.round((1 - this.joursRestants() / total) * 100) : 0;
  });

  ngOnInit() {
    this.service.tableauDeBord().subscribe({ next: (d) => this.donnees.set(d), error: (e) => this.erreur.set(messageErreur(e)) });
    this.service.demandesUrgentes().subscribe({ next: (l) => this.demandes.set(l), error: () => undefined });
    this.service.dons().subscribe({ next: (l) => this.dons.set(l), error: () => undefined });
  }

  phraseDemandes(n: number): string {
    return n > 1 ? this.l.t('{n} demandes correspondent à votre groupe.', { n }) : this.l.t('Une demande correspond à votre groupe.');
  }
}
