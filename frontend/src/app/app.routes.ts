import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', loadComponent: () => import('./pages/accueil/accueil.component').then(m => m.AccueilComponent) },
  { path: 'inscription', loadComponent: () => import('./pages/inscription/inscription.component').then(m => m.InscriptionComponent) },
  { path: 'connexion', loadComponent: () => import('./pages/connexion/connexion.component').then(m => m.ConnexionComponent) },
  { path: 'verification-code', loadComponent: () => import('./pages/verification-code/verification-code.component').then(m => m.VerificationCodeComponent) },
  { path: 'connexion-google-succes', loadComponent: () => import('./pages/connexion-google-succes/connexion-google-succes.component').then(m => m.ConnexionGoogleSuccesComponent) },

  {
    path: '',
    loadComponent: () => import('./shared/components/navbar/navbar.component').then(m => m.NavbarComponent),
    canActivate: [authGuard],
    children: [
      { path: 'profil', loadComponent: () => import('./pages/profil/profil.component').then(m => m.ProfilComponent) },

      {
        path: 'donneur',
        canActivate: [roleGuard('DONNEUR')],
        children: [
          { path: 'tableau-de-bord', loadComponent: () => import('./pages/donneur/dashboard/dashboard.component').then(m => m.DonneurDashboardComponent) },
          { path: 'demandes-urgentes', loadComponent: () => import('./pages/donneur/demandes-urgentes/demandes-urgentes.component').then(m => m.DemandesUrgentesComponent) },
          { path: 'rendez-vous', loadComponent: () => import('./pages/donneur/rendez-vous/rendez-vous.component').then(m => m.RendezVousComponent) },
          { path: 'historique', loadComponent: () => import('./pages/donneur/historique/historique.component').then(m => m.HistoriqueComponent) }
        ]
      },
      {
        path: 'etablissement',
        canActivate: [roleGuard('ETABLISSEMENT')],
        children: [
          { path: 'tableau-de-bord', loadComponent: () => import('./pages/etablissement/dashboard/dashboard.component').then(m => m.EtablissementDashboardComponent) },
          { path: 'stock', loadComponent: () => import('./pages/etablissement/stock/stock.component').then(m => m.StockComponent) },
          { path: 'demandes', loadComponent: () => import('./pages/etablissement/demandes/demandes.component').then(m => m.DemandesComponent) },
          { path: 'rendez-vous', loadComponent: () => import('./pages/etablissement/rendez-vous/rendez-vous.component').then(m => m.RendezVousComponent) }
        ]
      },
      {
        path: 'coordinateur',
        canActivate: [roleGuard('COORDINATEUR')],
        children: [
          { path: 'tableau-de-bord', loadComponent: () => import('./pages/coordinateur/dashboard/dashboard.component').then(m => m.CoordinateurDashboardComponent) },
          { path: 'utilisateurs', loadComponent: () => import('./pages/coordinateur/utilisateurs/utilisateurs.component').then(m => m.UtilisateursComponent) },
          { path: 'demandes', loadComponent: () => import('./pages/coordinateur/demandes/demandes.component').then(m => m.DemandesComponent) },
          { path: 'alertes', loadComponent: () => import('./pages/coordinateur/alertes/alertes.component').then(m => m.AlertesComponent) }
        ]
      }
    ]
  },

  { path: '**', redirectTo: '' }
];
