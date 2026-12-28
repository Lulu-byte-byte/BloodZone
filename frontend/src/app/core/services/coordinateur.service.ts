import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { DemandeUrgente, DossierAutorisation, EvenementSecurite, MessageContact, PhotoAVerifier, TableauDeBordCoordinateur, UtilisateurAdmin, VerificationAutorisation } from '../models/modeles';

@Injectable({ providedIn: 'root' })
export class CoordinateurService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/coordinateur`;

  tableauDeBord(): Observable<TableauDeBordCoordinateur> {
    return this.http.get<TableauDeBordCoordinateur>(`${this.base}/tableau-de-bord`);
  }

  utilisateurs(): Observable<UtilisateurAdmin[]> {
    return this.http.get<UtilisateurAdmin[]>(`${this.base}/utilisateurs`);
  }

  verifications(): Observable<DossierAutorisation[]> {
    return this.http.get<DossierAutorisation[]>(`${this.base}/verifications`);
  }

  dossier(id: number): Observable<DossierAutorisation> {
    return this.http.get<DossierAutorisation>(`${this.base}/etablissements/${id}/dossier`);
  }

  /** Chaque ouverture est inscrite au journal de sécurité. */
  piece(id: number): Observable<Blob> {
    return this.http.get(`${this.base}/etablissements/${id}/autorisation`, { responseType: 'blob' });
  }

  validerEtablissement(id: number, controles: VerificationAutorisation): Observable<void> {
    return this.http.put<void>(`${this.base}/etablissements/${id}/valider`, controles);
  }

  demanderAutrePiece(id: number, message: string): Observable<void> {
    return this.http.put<void>(`${this.base}/etablissements/${id}/autre-piece`, { message });
  }

  refuserEtablissement(id: number, message: string): Observable<void> {
    return this.http.put<void>(`${this.base}/etablissements/${id}/rejeter`, { message });
  }

  photos(): Observable<PhotoAVerifier[]> {
    return this.http.get<PhotoAVerifier[]>(`${this.base}/photos`);
  }

  photo(id: number): Observable<Blob> {
    return this.http.get(`${this.base}/etablissements/${id}/photo`, { responseType: 'blob' });
  }

  approuverPhoto(id: number): Observable<void> {
    return this.http.put<void>(`${this.base}/etablissements/${id}/photo/approuver`, {});
  }

  refuserPhoto(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/etablissements/${id}/photo`);
  }

  changerAcces(id: number, action: 'desactiver' | 'reactiver'): Observable<void> {
    return this.http.put<void>(`${this.base}/utilisateurs/${id}/${action}`, {});
  }

  messages(): Observable<MessageContact[]> {
    return this.http.get<MessageContact[]>(`${this.base}/messages`);
  }

  messageTraite(id: number): Observable<void> {
    return this.http.put<void>(`${this.base}/messages/${id}/traite`, {});
  }

  journal(): Observable<EvenementSecurite[]> {
    return this.http.get<EvenementSecurite[]>(`${this.base}/journal`);
  }

  demandes(): Observable<DemandeUrgente[]> {
    return this.http.get<DemandeUrgente[]>(`${this.base}/demandes-urgentes`);
  }

  diffuserAlerte(groupeSanguin: string, message: string): Observable<{ destinataires: number }> {
    return this.http.post<{ destinataires: number }>(`${this.base}/alertes`, { groupeSanguin, message });
  }
}
