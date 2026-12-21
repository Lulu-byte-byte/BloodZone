import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { DemandeUrgente, GROUPES_SANGUINS } from '../../../core/models/modeles';
import { dansJours, dateIso, messageErreur } from '../../../core/outils';
import { EtablissementService } from '../../../core/services/etablissement.service';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';
import { GouttesComponent } from '../../../shared/components/gouttes/gouttes.component';
import { PartageComponent } from '../../../shared/components/partage/partage.component';

@Component({
  selector: 'bz-etablissement-demandes',
  standalone: true,
  imports: [DatePipe, ReactiveFormsModule, ConfirmDialogComponent, GouttesComponent, PartageComponent],
  templateUrl: './demandes.component.html',
  changeDetection: ChangeDetectionStrategy.Eager,
  styleUrl: './demandes.component.scss'
})
export class DemandesComponent implements OnInit {
  private service = inject(EtablissementService);
  groupes = GROUPES_SANGUINS;
  aujourdhui = dateIso(new Date());
  limite = dateIso(dansJours(59));
  demandes = signal<DemandeUrgente[] | null>(null);
  formulaireOuvert = signal(false);
  publiee = signal<DemandeUrgente | null>(null);
  aClore = signal<DemandeUrgente | null>(null);
  envoi = signal(false);
  erreur = signal<string | null>(null);

  formulaire = inject(FormBuilder).nonNullable.group({
    groupeSanguinRecherche: '',
    quantiteNecessaire: 1,
    niveauUrgence: 'ELEVEE',
    jour: dateIso(dansJours(2)),
    heure: '18:00',
    description: ''
  });

  ngOnInit() {
    this.charger();
  }

  private charger() {
    this.service.demandes().subscribe({ next: (l) => this.demandes.set(l), error: (e) => this.erreur.set(messageErreur(e)) });
  }

  publier() {
    const v = this.formulaire.getRawValue();
    if (!v.groupeSanguinRecherche) return this.erreur.set('Choisissez le groupe du patient.');
    if (!v.jour || !v.heure) return this.erreur.set('Indiquez la date et l\'heure limites.');
    this.erreur.set(null);
    this.envoi.set(true);
    this.service.publierDemande({
      groupeSanguinRecherche: v.groupeSanguinRecherche,
      quantiteNecessaire: v.quantiteNecessaire,
      niveauUrgence: v.niveauUrgence,
      description: v.description,
      dateLimite: `${v.jour}T${v.heure}:00`
    }).subscribe({
      next: (d) => {
        this.envoi.set(false);
        this.publiee.set(d);
        this.formulaireOuvert.set(false);
        this.formulaire.reset();
        this.charger();
      },
      error: (e) => { this.envoi.set(false); this.erreur.set(messageErreur(e)); }
    });
  }

  clore() {
    const d = this.aClore();
    this.aClore.set(null);
    if (!d) return;
    this.service.cloturerDemande(d.id).subscribe({
      next: () => { this.publiee.set(null); this.charger(); },
      error: (e) => this.erreur.set(messageErreur(e))
    });
  }

  motif(d: DemandeUrgente): string {
    return d.motifCloture === 'COMPLETE' ? 'Complète le' : d.motifCloture === 'ETABLISSEMENT' ? 'Fermée le' : 'Expirée le';
  }
}
