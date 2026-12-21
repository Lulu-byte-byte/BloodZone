import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { DemandeUrgente, EvenementSecurite, MessageContact, TableauDeBordCoordinateur, UtilisateurAdmin } from '../models/modeles';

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

  deciderEtablissement(id: number, decision: 'valider' | 'rejeter'): Observable<void> {
    return this.http.put<void>(`${this.base}/etablissements/${id}/${decision}`, {});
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
