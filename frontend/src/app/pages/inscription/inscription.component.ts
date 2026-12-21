import { Component, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { VILLES } from '../../core/models/modeles';
import { messageErreur } from '../../core/outils';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'bz-inscription',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  changeDetection: ChangeDetectionStrategy.Eager,
  templateUrl: './inscription.component.html'
})
export class InscriptionComponent {
  auth = inject(AuthService);
  private router = inject(Router);
  villes = VILLES;
  etablissement = signal(inject(ActivatedRoute).snapshot.queryParamMap.get('type') === 'etablissement');
  envoi = signal(false);
  erreur = signal<string | null>(null);

  formulaire = inject(FormBuilder).nonNullable.group({
    nom: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', [Validators.required, Validators.minLength(8)]],
    ville: ['', Validators.required],
    nomEtablissement: [''],
    typeEtablissement: ['HOPITAL'],
    adresse: [''],
    telephone: ['']
  });

  choisir(etablissement: boolean) {
    this.etablissement.set(etablissement);
    this.erreur.set(null);
  }

  private premierProbleme(): string | null {
    const { nom, ville, email, motDePasse } = this.formulaire.controls;
    const v = this.formulaire.getRawValue();
    if (nom.invalid) return 'Indiquez votre nom.';
    if (this.etablissement() && !v.nomEtablissement.trim()) return "Indiquez le nom de l'établissement.";
    if (this.etablissement() && !v.telephone.trim()) return 'Indiquez le téléphone de la banque de sang.';
    if (ville.invalid) return 'Indiquez votre ville.';
    if (email.invalid) return 'Vérifiez votre adresse email.';
    if (motDePasse.invalid) return 'Le mot de passe doit contenir au moins 8 caractères.';
    return null;
  }

  soumettre() {
    this.erreur.set(this.premierProbleme());
    if (this.erreur()) return;
    this.envoi.set(true);
    const v = this.formulaire.getRawValue();
    this.auth.inscrire({ ...v, role: this.etablissement() ? 'ETABLISSEMENT' : 'DONNEUR' }).subscribe({
      next: () => this.router.navigate(['/verification-code'], { queryParams: { email: v.email.trim() } }),
      error: (e) => {
        this.envoi.set(false);
        this.erreur.set(messageErreur(e));
      }
    });
  }
}
