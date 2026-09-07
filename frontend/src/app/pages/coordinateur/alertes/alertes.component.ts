import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CoordinateurService } from '../../../core/services/coordinateur.service';
import { GROUPES_SANGUINS } from '../../../core/models/modeles';

@Component({
  selector: 'bz-coordinateur-alertes',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './alertes.component.html',
  styleUrl: './alertes.component.scss'
})
export class AlertesComponent {
  private fb = inject(FormBuilder);
  private coordinateurService = inject(CoordinateurService);

  groupesSanguins = ['TOUS', ...GROUPES_SANGUINS];
  envoiEnCours = signal(false);
  succes = signal<string | null>(null);

  formulaire = this.fb.group({
    groupeSanguin: ['TOUS', Validators.required],
    message: ['', Validators.required]
  });

  envoyer() {
    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }
    this.envoiEnCours.set(true);
    this.succes.set(null);
    const v = this.formulaire.getRawValue();

    this.coordinateurService.diffuserAlerte(v.groupeSanguin!, v.message!).subscribe({
      next: () => {
        this.envoiEnCours.set(false);
        this.succes.set('Alerte diffusée avec succès.');
        this.formulaire.reset({ groupeSanguin: 'TOUS', message: '' });
      },
      error: () => this.envoiEnCours.set(false)
    });
  }
}