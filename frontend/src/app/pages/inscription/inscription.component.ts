import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { Role } from '../../core/models/modeles';

@Component({
  selector: 'bz-inscription',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './inscription.component.html',
  styleUrl: './inscription.component.scss'
})
export class InscriptionComponent {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private router = inject(Router);

  chargement = signal(false);
  erreur = signal<string | null>(null);
  roleChoisi = signal<Role>('DONNEUR');

  formulaire = this.fb.group({
    nom: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', [Validators.required, Validators.minLength(6)]],
    nomEtablissement: [''],
    typeEtablissement: ['HOPITAL'],
    ville: [''],
    adresse: [''],
    telephone: ['']
  });

  choisirRole(role: Role) {
    this.roleChoisi.set(role);
  }

  soumettre() {
    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }
    this.erreur.set(null);
    this.chargement.set(true);

    const valeurs = this.formulaire.getRawValue();
    this.auth.inscrire({
      nom: valeurs.nom!,
      email: valeurs.email!,
      motDePasse: valeurs.motDePasse!,
      role: this.roleChoisi(),
      nomEtablissement: valeurs.nomEtablissement || undefined,
      typeEtablissement: valeurs.typeEtablissement || undefined,
      ville: valeurs.ville || undefined,
      adresse: valeurs.adresse || undefined,
      telephone: valeurs.telephone || undefined
    }).subscribe({
      next: () => {
        this.chargement.set(false);
        this.router.navigate(['/verification-code'], { queryParams: { email: valeurs.email } });
      },
      error: (err) => {
        this.chargement.set(false);
        this.erreur.set(err?.error?.message ?? 'Une erreur est survenue lors de l\'inscription');
      }
    });
  }
}