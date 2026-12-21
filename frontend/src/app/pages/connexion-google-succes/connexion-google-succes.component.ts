import { Component, OnInit, inject } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { ProfilService } from '../../core/services/profil.service';

@Component({
  selector: 'bz-connexion-google-succes',
  standalone: true,
  template: `<main class="etroit"><p role="status">Connexion en cours…</p></main>`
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
