import { TrPipe, DateLPipe } from '../../core/i18n/tr.pipe';
import { RouterLink } from '@angular/router';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { GROUPES_SANGUINS, ProfilResponse, VILLES } from '../../core/models/modeles';
import { dateIso, messageErreur, normaliserTelephone, telephoneCamerounais } from '../../core/outils';
import { ChampValideDirective } from '../../shared/directives/champ-valide.directive';
import { AuthService } from '../../core/services/auth.service';
import { ProfilService } from '../../core/services/profil.service';
import { AvatarComponent } from '../../shared/components/avatar/avatar.component';

@Component({
  selector: 'bz-profil',
  standalone: true,
  imports: [ReactiveFormsModule, AvatarComponent, RouterLink, ChampValideDirective, TrPipe, DateLPipe],
  templateUrl: './profil.component.html',
  styleUrl: './profil.component.scss'
})
export class ProfilComponent implements OnInit {
  service = inject(ProfilService);
  auth = inject(AuthService);
  groupes = GROUPES_SANGUINS;
  villes = VILLES;
  aujourdhui = dateIso(new Date());
  profil = signal<ProfilResponse | null>(null);
  envoi = signal(false);
  envoiPhoto = signal(false);
  succes = signal<string | null>(null);
  erreur = signal<string | null>(null);

  formulaire = inject(FormBuilder).nonNullable.group({
    nom: '', groupeSanguin: '', dateNaissance: '', dateDernierDon: '', ville: '', telephone: ['', telephoneCamerounais],
    nomEtablissement: '', adresse: '', alertesEmail: true
  });

  ngOnInit() {
    this.service.consulter().subscribe({ next: (p) => this.afficher(p), error: (e) => this.erreur.set(messageErreur(e)) });
  }

  private afficher(p: ProfilResponse) {
    this.profil.set(p);
    this.auth.actualiserDepuis(p);
    this.formulaire.setValue({
      nom: p.nom, groupeSanguin: p.groupeSanguin ?? '', dateNaissance: p.dateNaissance ?? '', dateDernierDon: p.dateDernierDon ?? '',
      ville: p.ville ?? '', telephone: p.telephone ?? '', nomEtablissement: p.nomEtablissement ?? '', adresse: p.adresse ?? '',
      alertesEmail: p.alertesEmail
    });
  }

  enregistrer() {
    const v = this.formulaire.getRawValue();
    if (!v.nom.trim()) return this.erreur.set('Indiquez votre nom.');
    if (this.formulaire.controls.telephone.invalid) return this.erreur.set('Ce numéro ne semble pas camerounais : 9 chiffres commençant par 6 ou 2.');
    this.envoi.set(true);
    this.suivre(this.service.mettreAJour({ ...v, telephone: normaliserTelephone(v.telephone) ?? v.telephone, dateNaissance: v.dateNaissance || null, dateDernierDon: v.dateDernierDon || null }), 'Profil enregistré.');
  }

  suppressionOuverte = signal(false);
  suppressionEnCours = signal(false);
  erreurSuppression = signal<string | null>(null);

  mdpSuppr = signal('');
  motSuppr = signal('');

  supprimerCompte() {
    this.suppressionEnCours.set(true);
    this.erreurSuppression.set(null);
    this.service.supprimerCompte(this.mdpSuppr(), this.motSuppr()).subscribe({
      next: () => { this.service.oublier(); this.auth.deconnecter('/'); },
      error: (e) => { this.suppressionEnCours.set(false); this.erreurSuppression.set(messageErreur(e)); }
    });
  }

  partout() {
    this.auth.deconnecterPartout().subscribe({ error: (e) => this.erreur.set(messageErreur(e)) });
  }

  async choisirPhoto(champ: HTMLInputElement) {
    const fichier = champ.files?.[0];
    champ.value = '';
    if (!fichier) return;
    this.envoiPhoto.set(true);
    this.erreur.set(null);
    try {
      this.suivre(await this.service.envoyerPhoto(fichier), 'Photo enregistrée.');
    } catch {
      this.envoiPhoto.set(false);
      this.erreur.set('Cette photo est illisible. Essayez une photo JPEG ou PNG.');
    }
  }

  retirerPhoto() {
    this.suivre(this.service.supprimerPhoto(), 'Photo retirée.');
  }

  private suivre(appel: Observable<ProfilResponse>, message: string) {
    this.erreur.set(null);
    this.succes.set(null);
    const fin = () => { this.envoi.set(false); this.envoiPhoto.set(false); };
    appel.subscribe({
      next: (p) => { fin(); this.afficher(p); this.succes.set(message); window.scrollTo({ top: 0 }); },
      error: (e) => { fin(); this.erreur.set(messageErreur(e)); window.scrollTo({ top: 0 }); }
    });
  }
}
