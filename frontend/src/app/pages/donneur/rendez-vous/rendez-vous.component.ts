import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Creneau, DemandePublique, Etablissement, RendezVous, TableauDeBordDonneur } from '../../../core/models/modeles';
import { dansJours, dateIso, heureCourte, messageErreur } from '../../../core/outils';
import { DonneurService } from '../../../core/services/donneur.service';
import { PublicService } from '../../../core/services/public.service';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'bz-donneur-rendez-vous',
  standalone: true,
  imports: [DatePipe, RouterLink, ConfirmDialogComponent],
  templateUrl: './rendez-vous.component.html',
  changeDetection: ChangeDetectionStrategy.Eager,
  styleUrl: './rendez-vous.component.scss'
})
export class RendezVousComponent implements OnInit {
  private service = inject(DonneurService);
  private publicService = inject(PublicService);
  private route = inject(ActivatedRoute);

  private listeChargee = signal(false);
  private demandeConnue = signal(!this.route.snapshot.queryParamMap.has('demande'));
  /** Les jours proposés dépendent de la demande : rien ne s'affiche avant de la connaître. */
  charge = computed(() => this.listeChargee() && this.demandeConnue());
  liste = signal<RendezVous[]>([]);
  eligibilite = signal<TableauDeBordDonneur | null>(null);
  etablissements = signal<Etablissement[]>([]);
  demande = signal<DemandePublique | null>(null);
  lieu = signal<number | null>(null);
  jour = signal<string | null>(null);
  creneaux = signal<Creneau[] | null>(null);
  creneau = signal<string | null>(null);
  aAnnuler = signal<RendezVous | null>(null);
  envoi = signal(false);
  erreur = signal<string | null>(null);
  succes = signal<string | null>(null);
  heure = heureCourte;

  private estAVenir = (r: RendezVous) =>
    (r.statut === 'PLANIFIE' || r.statut === 'CONFIRME') && r.dateRendezVous >= dateIso(new Date());
  aVenir = computed(() => this.liste().find(this.estAVenir) ?? null);
  passes = computed(() => this.liste().filter((r) => !this.estAVenir(r)));

  /** 14 jours proposés, du premier jour possible pour ce donneur à la limite de la demande. */
  jours = computed(() => {
    const premier = this.eligibilite()?.prochaineDateEligibilite ?? '';
    const dernier = this.demande()?.dateLimite.slice(0, 10) ?? '9999';
    return Array.from({ length: 61 }, (_, i) => dateIso(dansJours(i))).filter((j) => j >= premier && j <= dernier).slice(0, 14);
  });

  ngOnInit() {
    this.recharger();
    this.service.etablissements().subscribe({ next: (l) => this.etablissements.set(l), error: () => undefined });
    const code = this.route.snapshot.queryParamMap.get('demande');
    if (code) {
      this.publicService.demande(code).subscribe({
        next: (d) => {
          if (d.ouverte && d.donneursManquants) {
            this.demande.set(d);
            this.lieu.set(d.etablissementId);
          } else {
            this.succes.set('Tous les donneurs de cette demande sont déjà trouvés. Vous pouvez donner pour la réserve.');
          }
          this.demandeConnue.set(true);
        },
        error: (e) => { this.demandeConnue.set(true); this.erreur.set(messageErreur(e)); }
      });
    }
  }

  private recharger() {
    forkJoin([this.service.rendezVous(), this.service.tableauDeBord()]).subscribe({
      next: ([liste, tableau]) => { this.liste.set(liste); this.eligibilite.set(tableau); this.listeChargee.set(true); },
      error: (e) => this.erreur.set(messageErreur(e))
    });
  }

  choisirLieu(id: string) {
    this.lieu.set(Number(id));
    this.chargerCreneaux();
  }

  choisirJour(jour: string) {
    this.jour.set(jour);
    this.chargerCreneaux();
  }

  oublierDemande() {
    this.demande.set(null);
  }

  private chargerCreneaux() {
    this.creneau.set(null);
    this.creneaux.set(null);
    const lieu = this.lieu();
    const jour = this.jour();
    if (!lieu || !jour) return;
    this.service.creneaux(lieu, jour).subscribe({
      // Ignore une réponse arrivée après un changement de jour
      next: (l) => { if (jour === this.jour() && lieu === this.lieu()) this.creneaux.set(l); },
      error: (e) => this.erreur.set(messageErreur(e))
    });
  }

  reserver() {
    this.envoi.set(true);
    this.erreur.set(null);
    this.service.prendreRendezVous({
      profilEtablissementId: this.lieu()!,
      demandeUrgenteId: this.demande()?.id ?? null,
      dateRendezVous: this.jour()!,
      creneauHoraire: this.creneau()!,
      viaPartage: this.route.snapshot.queryParamMap.has('partage')
    }).subscribe({
      next: () => {
        this.envoi.set(false);
        this.succes.set("C'est noté. L'établissement va confirmer votre rendez-vous.");
        this.recharger();
      },
      error: (e) => {
        this.envoi.set(false);
        this.erreur.set(messageErreur(e));
        this.chargerCreneaux();
      }
    });
  }

  annuler() {
    const r = this.aAnnuler();
    this.aAnnuler.set(null);
    if (!r) return;
    this.service.annulerRendezVous(r.id).subscribe({
      next: () => { this.succes.set('Votre rendez-vous est annulé.'); this.recharger(); },
      error: (e) => this.erreur.set(messageErreur(e))
    });
  }
}
