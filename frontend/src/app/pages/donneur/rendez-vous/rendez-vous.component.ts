import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { DonneurService } from '../../../core/services/donneur.service';
import { RendezVous } from '../../../core/models/modeles';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'bz-donneur-rendez-vous',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, ConfirmDialogComponent],
  templateUrl: './rendez-vous.component.html',
  styleUrl: './rendez-vous.component.scss'
})
export class RendezVousComponent implements OnInit {
  private fb = inject(FormBuilder);
  private donneurService = inject(DonneurService);
  private route = inject(ActivatedRoute);

  rendezVousAVenir = signal<RendezVous[]>([]);
  chargement = signal(true);
  succes = signal<string | null>(null);
  erreur = signal<string | null>(null);
  envoiEnCours = signal(false);
  idASupprimer = signal<number | null>(null);

  formulaire = this.fb.group({
    profilEtablissementId: [null as number | null, Validators.required],
    demandeUrgenteId: [null as number | null],
    dateRendezVous: ['', Validators.required],
    creneauHoraire: ['', Validators.required]
  });

  ngOnInit() {
    const params = this.route.snapshot.queryParamMap;
    const etablissementId = params.get('profilEtablissementId');
    const demandeId = params.get('demandeUrgenteId');
    if (etablissementId) {
      this.formulaire.patchValue({
        profilEtablissementId: Number(etablissementId),
        demandeUrgenteId: demandeId ? Number(demandeId) : null
      });
    }
    this.charger();
  }

  charger() {
    this.chargement.set(false);
  }

  soumettre() {
    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }
    this.erreur.set(null);
    this.envoiEnCours.set(true);
    const v = this.formulaire.getRawValue();

    this.donneurService.prendreRendezVous({
      profilEtablissementId: v.profilEtablissementId!,
      demandeUrgenteId: v.demandeUrgenteId ?? undefined,
      dateRendezVous: v.dateRendezVous!,
      creneauHoraire: v.creneauHoraire!
    }).subscribe({
      next: (rdv) => {
        this.envoiEnCours.set(false);
        this.succes.set('Votre rendez-vous a bien été enregistré.');
        this.rendezVousAVenir.update((liste) => [rdv, ...liste]);
        this.formulaire.reset();
      },
      error: (err) => {
        this.envoiEnCours.set(false);
        this.erreur.set(err?.error?.message ?? 'Impossible de créer ce rendez-vous');
      }
    });
  }

  demanderAnnulation(id: number) {
    this.idASupprimer.set(id);
  }

  confirmerAnnulation() {
    const id = this.idASupprimer();
    if (!id) return;
    this.donneurService.annulerRendezVous(id).subscribe(() => {
      this.rendezVousAVenir.update((liste) => liste.filter((r) => r.id !== id));
      this.idASupprimer.set(null);
    });
  }
}