import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { DemandeUrgente, Don, DossierAutorisation, DossierAutorisationRequest, ProfilResponse, RendezVous, StockSang, TableauDeBordEtablissement } from '../models/modeles';

@Injectable({ providedIn: 'root' })
export class EtablissementService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/etablissement`;

  dossier(): Observable<DossierAutorisation> {
    return this.http.get<DossierAutorisation>(`${this.base}/dossier`);
  }

  deposerDossier(donnees: DossierAutorisationRequest, piece: File): Observable<DossierAutorisation> {
    const corps = new FormData();
    corps.append('donnees', new Blob([JSON.stringify(donnees)], { type: 'application/json' }));
    corps.append('piece', piece, piece.name);
    return this.http.put<DossierAutorisation>(`${this.base}/dossier`, corps);
  }

  /** La photo de l'établissement, même en attente d'accord, pour l'aperçu. */
  photo(): Observable<Blob> {
    return this.http.get(`${this.base}/photo`, { responseType: 'blob' });
  }

  envoyerPhoto(fichier: Blob): Observable<ProfilResponse> {
    const corps = new FormData();
    corps.append('photo', fichier, 'facade.jpg');
    return this.http.put<ProfilResponse>(`${this.base}/photo`, corps);
  }

  supprimerPhoto(): Observable<ProfilResponse> {
    return this.http.delete<ProfilResponse>(`${this.base}/photo`);
  }

  tableauDeBord(): Observable<TableauDeBordEtablissement> {
    return this.http.get<TableauDeBordEtablissement>(`${this.base}/tableau-de-bord`);
  }

  stock(): Observable<StockSang[]> {
    return this.http.get<StockSang[]>(`${this.base}/stock`);
  }

  mettreAJourStock(groupeSanguin: string, quantitePoches: number): Observable<StockSang> {
    return this.http.put<StockSang>(`${this.base}/stock/${encodeURIComponent(groupeSanguin)}`, { quantitePoches });
  }

  demandes(): Observable<DemandeUrgente[]> {
    return this.http.get<DemandeUrgente[]>(`${this.base}/demandes-urgentes`);
  }

  publierDemande(demande: {
    groupeSanguinRecherche: string; quantiteNecessaire: number; niveauUrgence: string; description: string; dateLimite: string;
  }): Observable<DemandeUrgente> {
    return this.http.post<DemandeUrgente>(`${this.base}/demandes-urgentes`, demande);
  }

  cloturerDemande(id: number): Observable<void> {
    return this.http.put<void>(`${this.base}/demandes-urgentes/${id}/cloturer`, {});
  }

  rendezVous(): Observable<RendezVous[]> {
    return this.http.get<RendezVous[]>(`${this.base}/rendez-vous`);
  }

  changerStatut(id: number, statut: 'CONFIRME' | 'ANNULE' | 'ABSENT'): Observable<RendezVous> {
    return this.http.put<RendezVous>(`${this.base}/rendez-vous/${id}/confirmer`, { statut });
  }

  enregistrerDon(rendezVousId: number, quantiteMl: number, groupeTeste: string | null): Observable<Don> {
    return this.http.post<Don>(`${this.base}/dons`, { rendezVousId, quantiteMl, groupeTeste });
  }

  dons(): Observable<Don[]> {
    return this.http.get<Don[]>(`${this.base}/dons`);
  }

  enregistrerAnalyse(id: number, conforme: boolean): Observable<Don> {
    return this.http.put<Don>(`${this.base}/dons/${id}/analyse`, { conforme });
  }
}
