import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'bz-connexion',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './connexion.component.html',
  styleUrl: './connexion.component.scss'
})
export class ConnexionComponent {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private router = inject(Router);

  chargement = signal(false);
  erreur = signal<string | null>(null);

  formulaire = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', Validators.required]
  });

  soumettre() {
    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }
    this.erreur.set(null);
    this.chargement.set(true);

    this.auth.connecter(this.formulaire.getRawValue() as any).subscribe({
      next: (utilisateur) => {
        this.chargement.set(false);
        this.rediriger(utilisateur.role);
      },
      error: (err) => {
        this.chargement.set(false);
        this.erreur.set(err?.error?.message ?? 'Email ou mot de passe incorrect');
      }
    });
  }

  private rediriger(role: string) {
    switch (role) {
      case 'DONNEUR': this.router.navigate(['/donneur/tableau-de-bord']); break;
      case 'ETABLISSEMENT': this.router.navigate(['/etablissement/tableau-de-bord']); break;
      case 'COORDINATEUR': this.router.navigate(['/coordinateur/tableau-de-bord']); break;
      default: this.router.navigate(['/profil']);
    }
  }

  connexionGoogle() {
    window.location.href = this.auth.urlConnexionGoogle();
  }
}