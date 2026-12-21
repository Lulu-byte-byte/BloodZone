import { TrPipe } from '../../core/i18n/tr.pipe';
import { Component, OnInit, inject } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { ProfilService } from '../../core/services/profil.service';

@Component({
  selector: 'bz-connexion-google-succes',
  standalone: true,
  imports: [TrPipe],
  template: `<main class="etroit"><p role="status">{{ 'Connexion en cours…' | tr }}</p></main>`
})
export class ConnexionGoogleSuccesComponent implements OnInit {
  private router = inject(Router);
  private auth = inject(AuthService);
  private profil = inject(ProfilService);

  ngOnInit() {
    const jeton = new URLSearchParams(location.hash.slice(1)).get('token');
    if (!jeton) {
      this.router.navigateByUrl('/connexion');
      return;
    }
    this.auth.connexionAvecToken(jeton);
    this.profil.consulter().subscribe({
      next: (p) => { this.auth.actualiserDepuis(p); this.auth.ouvrirEspace(); },
      error: () => this.auth.deconnecter('/connexion')
    });
  }
}
