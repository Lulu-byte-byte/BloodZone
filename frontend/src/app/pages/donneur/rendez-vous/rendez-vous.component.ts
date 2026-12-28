import { TrPipe, DateLPipe } from '../../../core/i18n/tr.pipe';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Creneau, DemandePublique, Etablissement, RendezVous, TableauDeBordDonneur } from '../../../core/models/modeles';
import { dansJours, dateIso, heureCourte, messageErreur } from '../../../core/outils';
import { DonneurService } from '../../../core/services/donneur.service';
import { PublicService } from '../../../core/services/public.service';
import { AuthService } from '../../../core/services/auth.service';
import { LangueService } from '../../../core/i18n/langue.service';
import { PartageComponent } from '../../../shared/components/partage/partage.component';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'bz-donneur-rendez-vous',
  standalone: true,
  imports: [RouterLink, ConfirmDialogComponent, TrPipe, DateLPipe, PartageComponent],
  templateUrl: './rendez-vous.component.html',
  styleUrl: './rendez-vous.component.scss'
})
export class RendezVousComponent implements OnInit {
  private service = inject(DonneurService);
  private publicService = inject(PublicService);
  private route = inject(ActivatedRoute);
  private auth = inject(AuthService);
  private l = inject(LangueService);

  /** Le moment après la réservation : remercier, dire ce qui reste, et ce qui va se passer. */
  merci = signal<{ rdv: RendezVous; demande: DemandePublique | null } | null>(null);
  prenom = computed(() => (this.auth.utilisateur()?.nom ?? '').trim().split(/\s+/)[0] ?? '');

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
      next: (rdv) => {
        this.envoi.set(false);
        const code = this.demande()?.code;
        this.merci.set({ rdv, demande: null });
        // Le nombre de donneurs qui manquent encore, après cette réservation
        if (code) this.publicService.demande(code).subscribe({ next: (d) => this.merci.set({ rdv, demande: d }), error: () => undefined });
        this.recharger();
        window.scrollTo({ top: 0 });
      },
      error: (e) => {
        this.envoi.set(false);
        this.erreur.set(messageErreur(e));
        this.chargerCreneaux();
      }
    });
  }

  /** Fichier .ics : s'ouvre dans l'agenda du téléphone, sans compte Google ni application. */
  agenda(r: RendezVous): string {
    const [h, m] = r.creneauHoraire.split(':').map(Number);
    const debut = new Date(`${r.dateRendezVous}T00:00:00`);
    debut.setHours(h, m || 0, 0, 0);
    const fin = new Date(debut.getTime() + 60 * 60_000);
    const f = (d: Date) => d.toISOString().replace(/[-:]/g, '').replace(/\.\d{3}/, '');
    const lieu = [r.nomEtablissement, r.adresseEtablissement, r.villeEtablissement].filter(Boolean).join(', ');
    const texte = ['BEGIN:VCALENDAR', 'VERSION:2.0', 'PRODID:-//BloodZone//FR', 'BEGIN:VEVENT', `UID:rdv-${r.id}@bloodzone`,
      `DTSTAMP:${f(new Date())}`, `DTSTART:${f(debut)}`, `DTEND:${f(fin)}`,
      `SUMMARY:${this.l.t('Don de sang')} · ${r.nomEtablissement}`, `LOCATION:${lieu}`,
      `DESCRIPTION:${this.l.t("Apportez une pièce d'identité. Mangez et buvez normalement.")}`,
      'BEGIN:VALARM', 'TRIGGER:-PT12H', 'ACTION:DISPLAY', `DESCRIPTION:${this.l.t('Don de sang demain')}`, 'END:VALARM',
      'END:VEVENT', 'END:VCALENDAR'].join('\r\n');
    return 'data:text/calendar;charset=utf-8,' + encodeURIComponent(texte);
  }

  itineraire(r: RendezVous): string {
    const lieu = [r.nomEtablissement, r.adresseEtablissement, r.villeEtablissement, 'Cameroun'].filter(Boolean).join(', ');
    return `https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(lieu)}`;
  }

  /** La veille du rendez-vous, en toutes lettres. */
  veille(r: RendezVous): string {
    const d = new Date(`${r.dateRendezVous}T12:00:00`);
    d.setDate(d.getDate() - 1);
    return new Intl.DateTimeFormat(this.l.langue() === 'en' ? 'en-US' : 'fr-FR', { weekday: 'long' }).format(d);
  }

  annuler() {
    const r = this.aAnnuler();
    this.aAnnuler.set(null);
    if (!r) return;
    this.service.annulerRendezVous(r.id).subscribe({
      next: () => { this.merci.set(null); this.succes.set('Votre rendez-vous est annulé.'); this.recharger(); },
      error: (e) => this.erreur.set(messageErreur(e))
    });
  }
}
