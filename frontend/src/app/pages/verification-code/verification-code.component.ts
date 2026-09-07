import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'bz-verification-code',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './verification-code.component.html',
  styleUrl: './verification-code.component.scss'
})
export class VerificationCodeComponent implements OnInit {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  chargement = signal(false);
  renvoiEnCours = signal(false);
  erreur = signal<string | null>(null);
  succes = signal<string | null>(null);
  email = signal('');

  formulaire = this.fb.group({
    code: ['', [Validators.required, Validators.minLength(4), Validators.maxLength(6)]]
  });

  ngOnInit() {
    this.email.set(this.route.snapshot.queryParamMap.get('email') ?? '');
  }

  soumettre() {
    if (this.formulaire.invalid || !this.email()) return;
    this.erreur.set(null);
    this.chargement.set(true);

    this.auth.verifierCode(this.email(), this.formulaire.value.code!).subscribe({
      next: () => {
        this.chargement.set(false);
        this.router.navigate(['/connexion']);
      },
      error: (err) => {
        this.chargement.set(false);
        this.erreur.set(err?.error?.message ?? 'Code invalide');
      }
    });
  }

  renvoyer() {
    if (!this.email()) return;
    this.renvoiEnCours.set(true);
    this.erreur.set(null);
    this.succes.set(null);
    this.auth.renvoyerCode(this.email()).subscribe({
      next: () => { this.renvoiEnCours.set(false); this.succes.set('Un nouveau code vient d\'être envoyé.'); },
      error: (err) => { this.renvoiEnCours.set(false); this.erreur.set(err?.error?.message ?? 'Impossible de renvoyer un code'); }
    });
  }
}