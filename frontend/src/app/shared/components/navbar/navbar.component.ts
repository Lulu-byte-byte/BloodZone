import { ChoixLangueComponent } from '../choix-langue/choix-langue.component';
import { TrPipe } from '../../../core/i18n/tr.pipe';
import { Component, OnInit, computed, effect, inject } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { Role } from '../../../core/models/modeles';
import { AuthService } from '../../../core/services/auth.service';
import { NotificationService } from '../../../core/services/notification.service';
import { ProfilService } from '../../../core/services/profil.service';
import { AvatarComponent } from '../avatar/avatar.component';

const LIENS: Record<Role, { chemin: string; libelle: string; icone: string }[]> = {
  DONNEUR: [
    { chemin: '/donneur/tableau-de-bord', libelle: 'Accueil', icone: 'M4 11l8-7 8 7v9h-6v-6h-4v6H4z' },
    { chemin: '/donneur/demandes-urgentes', libelle: 'Demandes', icone: 'M12 3s-7 8-7 12a7 7 0 0 0 14 0c0-4-7-12-7-12z' },
    { chemin: '/donneur/rendez-vous', libelle: 'Rendez-vous', icone: 'M4 6h16v14H4zM4 10h16M8 3v4M16 3v4' },
    { chemin: '/donneur/historique', libelle: 'Mes dons', icone: 'M5 5h14M5 12h14M5 19h9' }
  ],
  ETABLISSEMENT: [
    { chemin: '/etablissement/tableau-de-bord', libelle: 'Accueil', icone: 'M4 11l8-7 8 7v9h-6v-6h-4v6H4z' },
    { chemin: '/etablissement/demandes', libelle: 'Demandes', icone: 'M12 3s-7 8-7 12a7 7 0 0 0 14 0c0-4-7-12-7-12z' },
    { chemin: '/etablissement/rendez-vous', libelle: 'Donneurs', icone: 'M4 6h16v14H4zM4 10h16M8 3v4M16 3v4' },
    { chemin: '/etablissement/dons', libelle: 'Analyses', icone: 'M9 3h6M10 3v6l-5 10h14L14 9V3' },
    { chemin: '/etablissement/stock', libelle: 'Stock', icone: 'M4 8h16v12H4zM8 8V4h8v4' },
    { chemin: '/etablissement/fiche', libelle: 'Établissement', icone: 'M4 21V8l8-5 8 5v13M9 21v-6h6v6M12 8v4M10 10h4' }
  ],
  COORDINATEUR: [
    { chemin: '/coordinateur/tableau-de-bord', libelle: 'Réseau', icone: 'M4 20V10M10 20V4M16 20v-7M22 20H2' },
    { chemin: '/coordinateur/verifications', libelle: 'À vérifier', icone: 'M12 3l7 3v6c0 4-3 7.5-7 9-4-1.5-7-5-7-9V6zM9 12l2 2 4-4' },
    { chemin: '/coordinateur/utilisateurs', libelle: 'Comptes', icone: 'M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM4 21a8 8 0 0 1 16 0' },
    { chemin: '/coordinateur/demandes', libelle: 'Demandes', icone: 'M12 3s-7 8-7 12a7 7 0 0 0 14 0c0-4-7-12-7-12z' },
    { chemin: '/coordinateur/messages', libelle: 'Messages', icone: 'M3 6h18v12H3zM3 6l9 7 9-7' },
    { chemin: '/coordinateur/alertes', libelle: 'Alerte', icone: 'M4 10v4h4l8 5V5l-8 5zM19 9v6' }
  ]
};

@Component({
  selector: 'bz-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, RouterOutlet, AvatarComponent, TrPipe, ChoixLangueComponent],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.scss'
})
export class NavbarComponent implements OnInit {
  auth = inject(AuthService);
  notifications = inject(NotificationService);
  profil = inject(ProfilService);

  liens = computed(() => LIENS[this.auth.role() ?? 'DONNEUR']);

  constructor() {
    inject(Router).events.pipe(filter((e) => e instanceof NavigationEnd)).subscribe(() => {
      if (this.auth.estConnecte()) this.notifications.actualiser();
    });
    effect(() => { if (!this.auth.estConnecte()) this.profil.oublier(); }, { allowSignalWrites: true });
  }

  ngOnInit() {
    this.notifications.actualiser();
    this.profil.consulter().subscribe({ next: (p) => this.auth.actualiserDepuis(p), error: () => undefined });
  }
}
