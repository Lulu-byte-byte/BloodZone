import { BoutonGoogleComponent } from '../../shared/components/bouton-google/bouton-google.component';
import { TrPipe } from '../../core/i18n/tr.pipe';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { messageErreur } from '../../core/outils';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'bz-connexion',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, TrPipe, BoutonGoogleComponent],
  templateUrl: './connexion.component.html'
})
export class ConnexionComponent implements OnInit {
  auth = inject(AuthService);
  formulaire = inject(FormBuilder).nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', Validators.required],
    code: ''
  });
  private route = inject(ActivatedRoute);
  codeDemande = signal(false);
  envoi = signal(false);
  info = signal<string | null>(null);
  erreur = signal<string | null>(null);
  aActiver = signal(false);

  ngOnInit() {
    const q = this.route.snapshot.queryParams;
    if (q['session']) this.info.set('Votre session a expiré. Reconnectez-vous pour continuer.');
    if (q['active']) this.info.set('Votre compte est activé. Connectez-vous.');
    if (q['mdp']) this.info.set('Votre mot de passe est modifié. Connectez-vous.');
    if (q['erreur']) this.erreur.set(q['erreur']);
    if (q['email']) this.formulaire.patchValue({ email: q['email'] });
  }

  soumettre() {
    if (this.formulaire.invalid) {
      this.erreur.set('Indiquez votre email et votre mot de passe.');
      return;
    }
    this.envoi.set(true);
    this.erreur.set(null);
    this.auth.connecter(this.formulaire.getRawValue()).subscribe({
      next: (u) => {
        if (!u.codeRequis) return this.auth.ouvrirEspace();
        this.envoi.set(false);
        this.codeDemande.set(true);
        this.info.set('Un code vient d\'être envoyé à votre adresse email.');
      },
      error: (e) => {
        this.envoi.set(false);
        this.erreur.set(messageErreur(e));
        this.aActiver.set(this.erreur()!.includes('non activé'));
      }
    });
  }
}
