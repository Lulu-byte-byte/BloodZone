import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ProfilService } from '../../core/services/profil.service';
import { AuthService } from '../../core/services/auth.service';
import { GROUPES_SANGUINS, ProfilResponse } from '../../core/models/modeles';

@Component({
  selector: 'bz-profil',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './profil.component.html',
  styleUrl: './profil.component.scss'
})
export class ProfilComponent implements OnInit {
  private fb = inject(FormBuilder);
  private profilService = inject(ProfilService);
  public auth = inject(AuthService);

  profil = signal<ProfilResponse | null>(null);
  enEdition = signal(false);
  chargement = signal(true);
  enregistrement = signal(false);
  succes = signal<string | null>(null);
  groupesSanguins = GROUPES_SANGUINS;

  formulaire = this.fb.group({
    nom: [''],
    groupeSanguin: [''],
    dateNaissance: [''],
    ville: [''],
    telephone: [''],
    nomEtablissement: [''],
    adresse: ['']
  });

  ngOnInit() {
    this.charger();
  }

  charger() {
    this.chargement.set(true);
    this.profilService.consulter().subscribe((profil) => {
      this.profil.set(profil);
      this.formulaire.patchValue({
        nom: profil.nom,
        groupeSanguin: profil.groupeSanguin ?? '',
        dateNaissance: profil.dateNaissance ?? '',
        ville: profil.ville ?? '',
        telephone: profil.telephone ?? '',
        nomEtablissement: profil.nomEtablissement ?? '',
        adresse: profil.adresse ?? ''
      });
      this.chargement.set(false);
    });
  }

  activerEdition() {
    this.enEdition.set(true);
    this.succes.set(null);
  }

  annuler() {
    this.enEdition.set(false);
    this.charger();
  }

  enregistrer() {
    this.enregistrement.set(true);
    this.profilService.mettreAJour(this.formulaire.getRawValue() as any).subscribe({
      next: (profil) => {
        this.profil.set(profil);
        this.enregistrement.set(false);
        this.enEdition.set(false);
        this.succes.set('Profil mis à jour avec succès.');
      },
      error: () => { this.enregistrement.set(false); }
    });
  }
}