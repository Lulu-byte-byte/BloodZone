import { TrPipe, DateLPipe } from '../../../core/i18n/tr.pipe';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { Observable } from 'rxjs';
import { RouterLink } from '@angular/router';
import { EvenementSecurite, UtilisateurAdmin } from '../../../core/models/modeles';
import { messageErreur } from '../../../core/outils';
import { CoordinateurService } from '../../../core/services/coordinateur.service';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'bz-coordinateur-utilisateurs',
  standalone: true,
  imports: [ConfirmDialogComponent, TrPipe, DateLPipe, RouterLink],
  templateUrl: './utilisateurs.component.html',
  styleUrl: './utilisateurs.component.scss'
})
export class UtilisateursComponent implements OnInit {
  private service = inject(CoordinateurService);
  filtres = [
    { valeur: 'TOUS', libelle: 'Tous' },
    { valeur: 'DONNEUR', libelle: 'Donneurs' },
    { valeur: 'ETABLISSEMENT', libelle: 'Établissements' }
  ];
  utilisateurs = signal<UtilisateurAdmin[] | null>(null);
  filtre = signal('TOUS');
  recherche = signal('');
  journal = signal<EvenementSecurite[]>([]);
  libelles: Record<string, string> = {
    CONNEXION_COORDINATEUR: 'Connexion du coordinateur',
    CONNEXION_BLOQUEE: 'Trop de mots de passe faux',
    MOT_DE_PASSE_MODIFIE: 'Mot de passe modifié',
    APPAREILS_DECONNECTES: 'Appareils déconnectés',
    ETABLISSEMENT_VALIDE: 'Établissement accepté',
    ETABLISSEMENT_REFUSE: 'Établissement refusé',
    COMPTE_SUSPENDU: 'Compte suspendu',
    COMPTE_RETABLI: 'Compte rétabli',
    ALERTE_DIFFUSEE: 'Alerte envoyée',
    COMPTE_SUPPRIME: 'Compte supprimé',
    AUTORISATION_DEPOSEE: 'Autorisation envoyée',
    AUTORISATION_CONSULTEE: 'Autorisation consultée',
    AUTORISATION_VERIFIEE: 'Autorisation vérifiée',
    AUTORISATION_PIECE_DEMANDEE: 'Autre pièce demandée',
    PHOTO_ETABLISSEMENT_APPROUVEE: 'Photo approuvée',
    PHOTO_ETABLISSEMENT_RETIREE: 'Photo refusée'
  };
  aSuspendre = signal<UtilisateurAdmin | null>(null);
  erreur = signal<string | null>(null);

  enAttente = computed(() => (this.utilisateurs() ?? []).filter((u) => u.statutValidationEtablissement === 'EN_ATTENTE' && !u.suspendu));
  visibles = computed(() => {
    const mots = this.recherche().trim().toLowerCase();
    return (this.utilisateurs() ?? [])
      .filter((u) => this.filtre() === 'TOUS' || u.role === this.filtre())
      .filter((u) => !mots || [u.nom, u.email, u.ville, u.nomEtablissement].some((t) => t?.toLowerCase().includes(mots)));
  });

  ngOnInit() {
    this.charger();
  }

  private charger() {
    this.service.utilisateurs().subscribe({ next: (l) => this.utilisateurs.set(l), error: (e) => this.erreur.set(messageErreur(e)) });
    this.service.journal().subscribe({ next: (l) => this.journal.set(l), error: () => undefined });
  }

  etat(u: UtilisateurAdmin): string {
    if (u.suspendu) return 'Suspendu';
    if (!u.compteActif) return 'Email non vérifié';
    if (u.statutValidationEtablissement === 'EN_ATTENTE') return 'À vérifier';
    if (u.statutValidationEtablissement === 'REJETE') return 'Refusé';
    return 'Actif';
  }

  changer(u: UtilisateurAdmin, action: 'desactiver' | 'reactiver') {
    this.aSuspendre.set(null);
    this.lancer(this.service.changerAcces(u.id, action));
  }

  private lancer(appel: Observable<void>) {
    this.erreur.set(null);
    appel.subscribe({ next: () => this.charger(), error: (e) => this.erreur.set(messageErreur(e)) });
  }
}
