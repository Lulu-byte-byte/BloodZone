import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { ProfilService } from '../../core/services/profil.service';

@Component({
  selector: 'bz-connexion-google-succes',
  standalone: true,
  template: `
    <div class="bz-attente">
      <div class="bz-spinner"></div>
      <p>Connexion en cours…</p>
    </div>
  `,
  styles: [`
    .bz-attente { min-height: 100vh; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 18px; }
    .bz-spinner { width: 42px; height: 42px; border: 5px solid var(--bordure); border-top-color: var(--rouge); border-radius: 50%; animation: tourner 0.8s linear infinite; }
    @keyframes tourner { to { transform: rotate(360deg); } }
  `]
})
export class ConnexionGoogleSuccesComponent implements OnInit {
  constructor(private route: ActivatedRoute, private router: Router, private auth: AuthService, private profilService: ProfilService) {}

  ngOnInit() {
    const token = this.route.snapshot.queryParamMap.get('token');
    if (!token) {
      this.router.navigate(['/connexion']);
      return;
    }
    this.auth.connexionAvecToken(token);
    this.profilService.consulter().subscribe({
      next: (profil) => {
        this.auth.enregistrerSession({ nom: profil.nom, email: profil.email, role: profil.role, token });
        this.router.navigate(['/donneur/tableau-de-bord']);
      },
      error: () => this.router.navigate(['/connexion'])
    });
  }
}
