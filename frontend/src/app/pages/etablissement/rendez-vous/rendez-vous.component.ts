import { LangueService } from '../../../core/i18n/langue.service';
import { TrPipe, DateLPipe } from '../../../core/i18n/tr.pipe';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { GROUPES_SANGUINS, RendezVous } from '../../../core/models/modeles';
import { dateIso, heureCourte, messageErreur } from '../../../core/outils';
import { EtablissementService } from '../../../core/services/etablissement.service';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'bz-etablissement-rendez-vous',
  standalone: true,
  imports: [RouterLink, ConfirmDialogComponent, TrPipe, DateLPipe],
  templateUrl: './rendez-vous.component.html',
  styleUrl: './rendez-vous.component.scss'
})
export class RendezVousComponent implements OnInit {
  private l = inject(LangueService);
  private service = inject(EtablissementService);
  groupes = GROUPES_SANGUINS;
  aujourdhui = dateIso(new Date());
  liste = signal<RendezVous[] | null>(null);
  ouvert = signal<number | null>(null);
  groupe = signal<string | null>(null);
  volume = signal(450);
  aAnnuler = signal<RendezVous | null>(null);
  envoi = signal(false);
  erreur = signal<string | null>(null);
  succes = signal<string | null>(null);
  heure = heureCourte;

  private attendu = (r: RendezVous) => r.statut === 'PLANIFIE' || r.statut === 'CONFIRME';
  passes = computed(() => (this.liste() ?? []).filter((r) => !this.attendu(r)));
  aVenir = computed(() => {
    const jours = new Map<string, RendezVous[]>();
    const tries = (this.liste() ?? []).filter(this.attendu)
      .sort((a, b) => (a.dateRendezVous + a.creneauHoraire).localeCompare(b.dateRendezVous + b.creneauHoraire));
    for (const r of tries) jours.set(r.dateRendezVous, [...(jours.get(r.dateRendezVous) ?? []), r]);
    return [...jours].map(([date, rdv]) => ({ date, rdv }));
  });

  ngOnInit() {
    this.charger();
  }

  private charger() {
    this.service.rendezVous().subscribe({ next: (l) => this.liste.set(l), error: (e) => this.erreur.set(messageErreur(e)) });
  }

  changer(r: RendezVous, statut: 'CONFIRME' | 'ANNULE' | 'ABSENT') {
    this.aAnnuler.set(null);
    this.lancer(this.service.changerStatut(r.id, statut), statut === 'CONFIRME' ? this.l.t('{nom} est prévenu.', { nom: r.nomDonneur }) : 'Rendez-vous mis à jour.');
  }

  preparer(r: RendezVous) {
    this.ouvert.set(r.id);
    this.volume.set(450);
    this.groupe.set(r.groupeVerifie ? r.groupeSanguin : null);
  }

  enregistrer(evenement: Event, r: RendezVous) {
    evenement.preventDefault();
    this.succes.set(null);
    if (!this.groupe()) return this.erreur.set('Indiquez le groupe testé sur place.');
    this.lancer(this.service.enregistrerDon(r.id, this.volume(), this.groupe()),
      "Don enregistré. La poche entrera dans le stock après l'analyse.");
  }

  private lancer(appel: Observable<unknown>, message: string) {
    this.envoi.set(true);
    this.erreur.set(null);
    this.succes.set(null);
    appel.subscribe({
      next: () => { this.envoi.set(false); this.ouvert.set(null); this.succes.set(message); this.charger(); },
      error: (e) => { this.envoi.set(false); this.erreur.set(messageErreur(e)); }
    });
  }
}
