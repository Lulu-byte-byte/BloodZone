import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ConnexionRequest, InscriptionRequest, ProfilResponse, Role, Utilisateur } from '../models/modeles';

const CLE_STOCKAGE = 'bloodzone_utilisateur';
const CLE_RETOUR = 'bloodzone_retour';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private base = `${environment.apiUrl}/auth`;

  readonly utilisateur = signal<Utilisateur | null>(this.lire());
  readonly estConnecte = computed(() => this.utilisateur() !== null);
  readonly role = computed<Role | null>(() => this.utilisateur()?.role ?? null);

  private lire(): Utilisateur | null {
    try {
      return JSON.parse(localStorage.getItem(CLE_STOCKAGE) ?? 'null');
    } catch {
      return null;
    }
  }

  inscrire(req: InscriptionRequest, piece?: File | null): Observable<{ message: string }> {
    if (!piece) return this.http.post<{ message: string }>(`${this.base}/inscription`, req);
    // Un établissement envoie la copie de son acte avec le formulaire
    const corps = new FormData();
    corps.append('donnees', new Blob([JSON.stringify(req)], { type: 'application/json' }));
    corps.append('piece', piece, piece.name);
    return this.http.post<{ message: string }>(`${this.base}/inscription`, corps);
  }

  verifierCode(email: string, code: string): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(`${this.base}/verification-code`, { email, code });
  }

  renvoyerCode(email: string): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(`${this.base}/renvoi-code`, { email });
  }

  motDePasseOublie(email: string): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(`${this.base}/mot-de-passe-oublie`, { email });
  }

  reinitialiser(email: string, code: string, motDePasse: string): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(`${this.base}/reinitialisation`, { email, code, motDePasse });
  }

  connecter(req: ConnexionRequest): Observable<Utilisateur> {
    return this.http.post<Utilisateur>(`${this.base}/connexion`, req).pipe(
      tap((u) => { if (!u.codeRequis) this.enregistrer(u); })
    );
  }

  enregistrer(utilisateur: Utilisateur) {
    localStorage.setItem(CLE_STOCKAGE, JSON.stringify(utilisateur));
    this.utilisateur.set(utilisateur);
  }

  /** Après Google, seul le jeton est connu : le reste vient du profil. */
  connexionAvecToken(token: string) {
    this.enregistrer({ nom: '', email: '', role: 'DONNEUR', token });
  }

  actualiserDepuis(profil: ProfilResponse) {
    const actuel = this.utilisateur();
    if (actuel) this.enregistrer({ ...actuel, nom: profil.nom, email: profil.email, role: profil.role });
  }

  /** Mémorise la page voulue : elle survit à l'inscription et à l'activation du compte. */
  retenirRetour(url: string) {
    localStorage.setItem(CLE_RETOUR, url);
  }

  ouvrirEspace() {
    const retour = localStorage.getItem(CLE_RETOUR);
    localStorage.removeItem(CLE_RETOUR);
    if (retour?.startsWith('/') && !retour.startsWith('//')) {
      this.router.navigateByUrl(retour);
    } else {
      this.router.navigateByUrl(this.accueilEspace());
    }
  }

  accueilEspace(): string {
    switch (this.role()) {
      case 'DONNEUR': return '/donneur/tableau-de-bord';
      case 'ETABLISSEMENT': return '/etablissement/tableau-de-bord';
      case 'COORDINATEUR': return '/coordinateur/tableau-de-bord';
      default: return '/';
    }
  }

  deconnecter(destination = '/') {
    localStorage.removeItem(CLE_STOCKAGE);
    this.utilisateur.set(null);
    this.router.navigateByUrl(destination);
  }

  deconnecterPartout(): Observable<unknown> {
    return this.http.post(`${environment.apiUrl}/profil/deconnexion-partout`, {}).pipe(tap(() => this.deconnecter('/connexion')));
  }

  urlConnexionGoogle(): string {
    return `${environment.apiUrl.replace(/\/api\/?$/, '')}/oauth2/authorization/google`;
  }
}
