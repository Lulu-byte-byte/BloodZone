import { Component, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { messageErreur } from '../../core/outils';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'bz-verification-code',
  standalone: true,
  imports: [RouterLink],
  changeDetection: ChangeDetectionStrategy.Eager,
  templateUrl: './verification-code.component.html'
})
export class VerificationCodeComponent {
  private auth = inject(AuthService);
  private router = inject(Router);
  email = inject(ActivatedRoute).snapshot.queryParamMap.get('email') ?? '';
  envoi = signal(false);
  info = signal<string | null>(null);
  erreur = signal<string | null>(null);

  soumettre(evenement: Event, code: string) {
    evenement.preventDefault();
    this.info.set(null);
    this.erreur.set(/^\d{6}$/.test(code.trim()) ? null : 'Saisissez les 6 chiffres du code.');
    if (this.erreur()) return;
    this.envoi.set(true);
    this.auth.verifierCode(this.email, code.trim()).subscribe({
      next: () => this.router.navigate(['/connexion'], { queryParams: { active: 1, email: this.email } }),
      error: (e) => {
        this.envoi.set(false);
        this.erreur.set(messageErreur(e));
      }
    });
  }

  renvoyer() {
    this.info.set(null);
    this.erreur.set(null);
    this.auth.renvoyerCode(this.email).subscribe({
      next: (r) => this.info.set(r.message),
      error: (e) => this.erreur.set(messageErreur(e))
    });
  }
}
