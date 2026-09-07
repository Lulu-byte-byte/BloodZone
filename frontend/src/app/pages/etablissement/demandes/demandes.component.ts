import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { EtablissementService } from '../../../core/services/etablissement.service';
import { DemandeUrgente, GROUPES_SANGUINS } from '../../../core/models/modeles';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'bz-etablissement-demandes',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, ConfirmDialogComponent],
  templateUrl: './demandes.component.html',
  styleUrl: './demandes.component.scss'
})
export class DemandesComponent implements OnInit {
  demandes = signal<DemandeUrgente[]>([]);
  chargement = signal(true);
  envoiEnCours = signal(false);
  erreur = signal<string | null>(null);
  idACloturer = signal<number | null>(null);
  groupesSanguins = GROUPES_SANGUINS;

  formulaire!: FormGroup;

  constructor(private fb: FormBuilder, private etablissementService: EtablissementService) {
    this.formulaire = this.fb.group({
      groupeSanguinRecherche: ['A+', Validators.required],
      quantiteNecessaire: [1, [Validators.required, Validators.min(1)]],
      niveauUrgence: ['MOYENNE', Validators.required],
      description: [''],
      dateLimite: ['', Validators.required]
    });
  }

  ngOnInit() {
    this.charger();
  }

  charger() {
    this.chargement.set(true);
    this.etablissementService.mesDemandes().subscribe({
      next: (liste) => {
        this.demandes.set(liste);
        this.chargement.set(false);
      },
      error: () => this.chargement.set(false)
    });
  }

  publier() {
    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }
    this.erreur.set(null);
    this.envoiEnCours.set(true);
    const v = this.formulaire.getRawValue();

    this.etablissementService.publierDemande({
      groupeSanguinRecherche: v.groupeSanguinRecherche!,
      quantiteNecessaire: v.quantiteNecessaire!,
      niveauUrgence: v.niveauUrgence!,
      description: v.description ?? '',
      dateLimite: new Date(v.dateLimite!).toISOString()
    }).subscribe({
      next: (demande) => {
        this.demandes.update((liste) => [demande, ...liste]);
        this.envoiEnCours.set(false);
        this.formulaire.reset({ groupeSanguinRecherche: 'A+', quantiteNecessaire: 1, niveauUrgence: 'MOYENNE', description: '', dateLimite: '' });
      },
      error: (err) => {
        this.envoiEnCours.set(false);
        this.erreur.set(err?.error?.message ?? 'Impossible de publier cette demande');
      }
    });
  }

  demanderCloture(id: number) {
    this.idACloturer.set(id);
  }

  confirmerCloture() {
    const id = this.idACloturer();
    if (!id) return;
    this.etablissementService.cloturerDemande(id).subscribe(() => {
      this.demandes.update((liste) => liste.map((d) => (d.id === id ? { ...d, statut: 'CLOTUREE' } : d)));
      this.idACloturer.set(null);
    });
  }
}