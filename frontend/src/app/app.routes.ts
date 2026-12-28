import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';
import { etablissementValideGuard } from './core/guards/etablissement-valide.guard';

export const routes: Routes = [
  { path: 'connexion-google-succes', loadComponent: () => import('./pages/connexion-google-succes/connexion-google-succes.component').then((m) => m.ConnexionGoogleSuccesComponent) },
  {
    path: '',
    loadComponent: () => import('./shared/components/site/site.component').then((m) => m.SiteComponent),
    children: [
      { path: '', pathMatch: 'full', loadComponent: () => import('./pages/accueil/accueil.component').then((m) => m.AccueilComponent) },
      { path: 'd/:code', title: 'Demande de sang | BloodZone', loadComponent: () => import('./pages/demande-publique/demande-publique.component').then((m) => m.DemandePubliqueComponent) },
      { path: 'donner', title: 'Donner son sang | BloodZone', loadComponent: () => import('./pages/donner/donner.component').then((m) => m.DonnerComponent) },
      { path: 'demandes', title: 'Demandes urgentes | BloodZone', loadComponent: () => import('./pages/demandes/demandes-publiques.component').then((m) => m.DemandesPubliquesComponent) },
      { path: 'hopitaux', title: 'Hôpitaux | BloodZone', loadComponent: () => import('./pages/hopitaux/hopitaux.component').then((m) => m.HopitauxComponent) },
      { path: 'conseils', title: 'Conseils | BloodZone', loadComponent: () => import('./pages/conseils/conseils.component').then((m) => m.ConseilsComponent) },
      { path: 'conseils/:slug', title: 'Conseils | BloodZone', loadComponent: () => import('./pages/conseils/article.component').then((m) => m.ArticleComponent) },
      { path: 'contact', title: 'Contact | BloodZone', loadComponent: () => import('./pages/contact/contact.component').then((m) => m.ContactComponent) },
      { path: 'confidentialite', title: 'Confidentialité | BloodZone', data: { page: 'confidentialite' }, loadComponent: () => import('./pages/legal/legal.component').then((m) => m.LegalComponent) },
      { path: 'conditions', title: "Conditions d'utilisation | BloodZone", data: { page: 'conditions' }, loadComponent: () => import('./pages/legal/legal.component').then((m) => m.LegalComponent) },
      { path: 'accessibilite', title: 'Accessibilité | BloodZone', data: { page: 'accessibilite' }, loadComponent: () => import('./pages/legal/legal.component').then((m) => m.LegalComponent) },
      { path: 'inscription', loadComponent: () => import('./pages/inscription/inscription.component').then((m) => m.InscriptionComponent) },
      { path: 'connexion', loadComponent: () => import('./pages/connexion/connexion.component').then((m) => m.ConnexionComponent) },
      { path: 'verification-code', loadComponent: () => import('./pages/verification-code/verification-code.component').then((m) => m.VerificationCodeComponent) },
      { path: 'mot-de-passe-oublie', loadComponent: () => import('./pages/mot-de-passe-oublie/mot-de-passe-oublie.component').then((m) => m.MotDePasseOublieComponent) }
    ]
  },
  {
    path: '',
    loadComponent: () => import('./shared/components/navbar/navbar.component').then((m) => m.NavbarComponent),
    canActivate: [authGuard],
    children: [
      { path: 'profil', loadComponent: () => import('./pages/profil/profil.component').then((m) => m.ProfilComponent) },
      { path: 'notifications', loadComponent: () => import('./pages/notifications/notifications.component').then((m) => m.NotificationsComponent) },
      {
        path: 'donneur',
        canActivate: [roleGuard('DONNEUR')],
        children: [
          { path: 'tableau-de-bord', loadComponent: () => import('./pages/donneur/tableau-de-bord/tableau-de-bord.component').then((m) => m.DonneurDashboardComponent) },
          { path: 'demandes-urgentes', loadComponent: () => import('./pages/donneur/demandes-urgentes/demandes-urgentes.component').then((m) => m.DemandesUrgentesComponent) },
          { path: 'rendez-vous', loadComponent: () => import('./pages/donneur/rendez-vous/rendez-vous.component').then((m) => m.RendezVousComponent) },
          { path: 'historique', loadComponent: () => import('./pages/donneur/historique/historique.component').then((m) => m.HistoriqueComponent) }
        ]
      },
      {
        path: 'etablissement',
        canActivate: [roleGuard('ETABLISSEMENT')],
        children: [
          { path: 'dossier', title: 'Mon dossier | BloodZone', loadComponent: () => import('./pages/etablissement/dossier/dossier.component').then((m) => m.DossierComponent) },
          { path: 'fiche', title: 'Mon établissement | BloodZone', loadComponent: () => import('./pages/etablissement/fiche/fiche.component').then((m) => m.FicheComponent) },
          { path: '', canActivateChild: [etablissementValideGuard], children: [
          { path: 'tableau-de-bord', loadComponent: () => import('./pages/etablissement/tableau-de-bord/tableau-de-bord.component').then((m) => m.EtablissementDashboardComponent) },
          { path: 'demandes', loadComponent: () => import('./pages/etablissement/demandes/demandes.component').then((m) => m.DemandesComponent) },
          { path: 'rendez-vous', loadComponent: () => import('./pages/etablissement/rendez-vous/rendez-vous.component').then((m) => m.RendezVousComponent) },
          { path: 'dons', loadComponent: () => import('./pages/etablissement/dons/dons.component').then((m) => m.DonsComponent) },
          { path: 'stock', loadComponent: () => import('./pages/etablissement/stock/stock.component').then((m) => m.StockComponent) }
          ] }
        ]
      },
      {
        path: 'coordinateur',
        canActivate: [roleGuard('COORDINATEUR')],
        children: [
          { path: 'tableau-de-bord', loadComponent: () => import('./pages/coordinateur/tableau-de-bord/tableau-de-bord.component').then((m) => m.CoordinateurDashboardComponent) },
          { path: 'verifications', title: 'Vérifications | BloodZone', loadComponent: () => import('./pages/coordinateur/verifications/verifications.component').then((m) => m.VerificationsComponent) },
          { path: 'verifications/:id', title: 'Vérifier un dossier | BloodZone', loadComponent: () => import('./pages/coordinateur/verifications/verifier-dossier.component').then((m) => m.VerifierDossierComponent) },
          { path: 'utilisateurs', loadComponent: () => import('./pages/coordinateur/utilisateurs/utilisateurs.component').then((m) => m.UtilisateursComponent) },
          { path: 'demandes', loadComponent: () => import('./pages/coordinateur/demandes/demandes.component').then((m) => m.DemandesComponent) },
          { path: 'messages', loadComponent: () => import('./pages/coordinateur/messages/messages.component').then((m) => m.MessagesComponent) },
          { path: 'alertes', loadComponent: () => import('./pages/coordinateur/alertes/alertes.component').then((m) => m.AlertesComponent) }
        ]
      }
    ]
  },
  { path: '**', redirectTo: '' }
];
