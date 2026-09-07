import { Injectable, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ConnexionRequest, InscriptionRequest, Role, Utilisateur } from '../models/modeles';

const CLE_STOCKAGE = 'bloodzone_utilisateur';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private utilisateurSignal = signal<Utilisateur | null>(this.chargerDepuisStockage());

  utilisateur = computed(() => this.utilisateurSignal());
  estConnecte = computed(() => this.utilisateurSignal() !== null);
  role = computed<Role | null>(() => this.utilisateurSignal()?.role ?? null);

  constructor(private http: HttpClient) {}

  private chargerDepuisStockage(): Utilisateur | null {
    const brut = localStorage.getItem(CLE_STOCKAGE);
    return brut ? JSON.parse(brut) : null;
  }

  inscrire(req: InscriptionRequest): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(`${environment.apiUrl}/auth/inscription`, req);
  }

  verifierCode(email: string, code: string): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(`${environment.apiUrl}/auth/verification-code`, { email, code });
  }

  renvoyerCode(email: string): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(`${environment.apiUrl}/auth/renvoi-code`, { email });
  }

  connecter(req: ConnexionRequest): Observable<Utilisateur> {
    return this.http.post<Utilisateur>(`${environment.apiUrl}/auth/connexion`, req).pipe(
      tap((utilisateur) => this.enregistrerSession(utilisateur))
    );
  }

  enregistrerSession(utilisateur: Utilisateur) {
    localStorage.setItem(CLE_STOCKAGE, JSON.stringify(utilisateur));
    this.utilisateurSignal.set(utilisateur);
  }

  connexionAvecToken(token: string) {
    // Le contenu exact du profil sera rafraîchi via /api/profil après redirection Google.
    const utilisateurPartiel: Utilisateur = { nom: '', email: '', role: 'DONNEUR', token };
    this.enregistrerSession(utilisateurPartiel);
  }

  deconnecter() {
    this.http.post(`${environment.apiUrl}/auth/deconnexion`, {}).subscribe({
      complete: () => this.finaliserDeconnexion(),
      error: () => this.finaliserDeconnexion()
    });
  }

  deconnecterLocal() {
    this.finaliserDeconnexion();
  }

  private finaliserDeconnexion() {
    localStorage.removeItem(CLE_STOCKAGE);
    this.utilisateurSignal.set(null);
  }

  urlConnexionGoogle(): string {
    // Point vers l'endpoint d'autorisation OAuth2 standard de Spring Security
    // (/oauth2/authorization/{registrationId}), qui se trouve à la racine du
    // backend et non sous /api — pas une route applicative.
    const racineBackend = environment.apiUrl.replace(/\/api\/?$/, '');
    return `${racineBackend}/oauth2/authorization/google`;
  }
}
