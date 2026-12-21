import { Component, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { messageErreur } from '../../core/outils';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'bz-mot-de-passe-oublie',
  standalone: true,
  imports: [RouterLink],
  changeDetection: ChangeDetectionStrategy.Eager,
  templateUrl: './mot-de-passe-oublie.component.html'
})
export class MotDePasseOublieComponent {
  private auth = inject(AuthService);
  private router = inject(Router);
  email = signal(inject(ActivatedRoute).snapshot.queryParamMap.get('email') ?? '');
  codeEnvoye = signal(false);
  envoi = signal(false);
  info = signal<string | null>(null);
  erreur = signal<string | null>(null);

  demander(evenement: Event, email: string) {
    evenement.preventDefault();
    if (!email.includes('@')) return this.erreur.set('Vérifiez votre adresse email.');
    this.email.set(email.trim());
    this.lancer(this.auth.motDePasseOublie(this.email()), (message) => {
      this.codeEnvoye.set(true);
      this.info.set(message);
    });
  }

  changer(evenement: Event, code: string, motDePasse: string) {
    evenement.preventDefault();
    if (motDePasse.length < 8) return this.erreur.set('Le mot de passe doit contenir au moins 8 caractères.');
    this.lancer(this.auth.reinitialiser(this.email(), code.trim(), motDePasse),
      () => this.router.navigate(['/connexion'], { queryParams: { mdp: 1, email: this.email() } }));
  }

  private lancer(appel: Observable<{ message: string }>, reussite: (message: string) => void) {
    this.erreur.set(null);
    this.envoi.set(true);
    appel.subscribe({
      next: (r) => { this.envoi.set(false); reussite(r.message); },
      error: (e) => { this.envoi.set(false); this.erreur.set(messageErreur(e)); }
    });
  }
}
