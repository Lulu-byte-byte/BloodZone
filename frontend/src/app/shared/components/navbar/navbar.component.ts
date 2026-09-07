import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { ConfirmDialogComponent } from '../confirm-dialog/confirm-dialog.component';

interface LienNav {
  chemin: string;
  libelle: string;
}

@Component({
  selector: 'bz-navbar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive, RouterOutlet, ConfirmDialogComponent],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.scss'
})
export class NavbarComponent {
  boiteDeconnexionOuverte = signal(false);
  menuMobileOuvert = signal(false);

  liensParRole: Record<string, LienNav[]> = {
    DONNEUR: [
      { chemin: '/donneur/tableau-de-bord', libelle: 'Tableau de bord' },
      { chemin: '/donneur/demandes-urgentes', libelle: 'Demandes urgentes' },
      { chemin: '/donneur/rendez-vous', libelle: 'Mes rendez-vous' },
      { chemin: '/donneur/historique', libelle: 'Historique de dons' },
      { chemin: '/profil', libelle: 'Mon profil' }
    ],
    ETABLISSEMENT: [
      { chemin: '/etablissement/tableau-de-bord', libelle: 'Tableau de bord' },
      { chemin: '/etablissement/stock', libelle: 'Stock de sang' },
      { chemin: '/etablissement/demandes', libelle: 'Demandes urgentes' },
      { chemin: '/etablissement/rendez-vous', libelle: 'Rendez-vous' },
      { chemin: '/profil', libelle: 'Mon profil' }
    ],
    COORDINATEUR: [
      { chemin: '/coordinateur/tableau-de-bord', libelle: 'Tableau de bord' },
      { chemin: '/coordinateur/utilisateurs', libelle: 'Utilisateurs' },
      { chemin: '/coordinateur/demandes', libelle: 'Demandes du réseau' },
      { chemin: '/coordinateur/alertes', libelle: 'Diffuser une alerte' },
      { chemin: '/profil', libelle: 'Mon profil' }
    ]
  };

  constructor(public auth: AuthService) {}

  get liens(): LienNav[] {
    return this.liensParRole[this.auth.role() ?? ''] ?? [];
  }

  get libelleRole(): string {
    switch (this.auth.role()) {
      case 'DONNEUR': return 'Espace donneur';
      case 'ETABLISSEMENT': return 'Espace établissement';
      case 'COORDINATEUR': return 'Espace coordinateur';
      default: return '';
    }
  }

  demanderDeconnexion() {
    this.boiteDeconnexionOuverte.set(true);
  }

  confirmerDeconnexion() {
    this.boiteDeconnexionOuverte.set(false);
    this.auth.deconnecter();
  }
}
