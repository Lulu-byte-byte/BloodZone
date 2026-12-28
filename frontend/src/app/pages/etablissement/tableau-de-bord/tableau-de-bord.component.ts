import { LangueService } from '../../../core/i18n/langue.service';
import { TrPipe, DateLPipe } from '../../../core/i18n/tr.pipe';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { RendezVous, TableauDeBordEtablissement, DossierAutorisation } from '../../../core/models/modeles';
import { dateIso, heureCourte, messageErreur } from '../../../core/outils';
import { EtablissementService } from '../../../core/services/etablissement.service';
import { BarresMoisComponent } from '../../../shared/components/barres-mois/barres-mois.component';

@Component({
  selector: 'bz-etablissement-tableau-de-bord',
  standalone: true,
  imports: [RouterLink, BarresMoisComponent, TrPipe, DateLPipe],
  templateUrl: './tableau-de-bord.component.html',
  styleUrl: './tableau-de-bord.component.scss'
})
export class EtablissementDashboardComponent implements OnInit {
  private service = inject(EtablissementService);
  private l = inject(LangueService);
  donnees = signal<TableauDeBordEtablissement | null>(null);
  jour = signal<RendezVous[]>([]);
  erreur = signal<string | null>(null);
  dossier = signal<DossierAutorisation | null>(null);
  heure = heureCourte;

  titre = computed(() => {
    const n = this.jour().filter((r) => r.statut !== 'EFFECTUE').length;
    return n === 0 ? this.l.t("Aucun donneur à recevoir aujourd'hui")
      : this.l.t(n > 1 ? "{n} donneurs à recevoir aujourd'hui" : "{n} donneur à recevoir aujourd'hui", { n });
  });
  phraseStock = computed(() => {
    const d = this.donnees()!;
    if (d.stocks.every((s) => !s.dateMiseAJour)) return this.l.t("Vous n'avez pas encore saisi votre stock.");
    return this.l.t(d.stockTotal > 1 ? '{n} poches en tout.' : '{n} poche en tout.', { n: d.stockTotal })
      + (d.groupesEnRupture.length ? ' ' + this.l.t('Moins de 5 poches : {groupes}.', { groupes: d.groupesEnRupture.join(', ') }) : '');
  });

  ngOnInit() {
    this.service.dossier().subscribe({ next: (x) => this.dossier.set(x), error: () => undefined });
    this.service.tableauDeBord().subscribe({ next: (d) => this.donnees.set(d), error: (e) => this.erreur.set(messageErreur(e)) });
    const aujourdhui = dateIso(new Date());
    this.service.rendezVous().subscribe({
      next: (l) => this.jour.set(l.filter((r) => r.dateRendezVous === aujourdhui && ['PLANIFIE', 'CONFIRME', 'EFFECTUE'].includes(r.statut))
        .sort((a, b) => a.creneauHoraire.localeCompare(b.creneauHoraire))),
      error: () => undefined
    });
  }

  /** Écart avec le mois précédent, en pourcentage, quand il a un sens. */
  evolution = computed(() => {
    const d = this.donnees();
    if (!d || !d.donsCollectesMoisPrecedent) return '';
    const e = Math.round((d.donsCollectesMois - d.donsCollectesMoisPrecedent) / d.donsCollectesMoisPrecedent * 100);
    return this.l.t('{n} % sur un mois', { n: (e > 0 ? '+' : '') + e });
  });

  part(poches: number): number {
    const max = Math.max(10, ...this.donnees()!.stocks.map((s) => s.quantitePoches));
    return (poches / max) * 100;
  }
}
