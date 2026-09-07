import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { DemandeUrgente, TableauDeBordCoordinateur, UtilisateurAdmin } from '../models/modeles';

@Injectable({ providedIn: 'root' })
export class CoordinateurService {
  private base = `${environment.apiUrl}/coordinateur`;
  constructor(private http: HttpClient) {}

  tableauDeBord(): Observable<TableauDeBordCoordinateur> {
    return this.http.get<TableauDeBordCoordinateur>(`${this.base}/tableau-de-bord`);
  }

  utilisateurs(): Observable<UtilisateurAdmin[]> {
    return this.http.get<UtilisateurAdmin[]>(`${this.base}/utilisateurs`);
  }

  validerEtablissement(id: number): Observable<void> {
    return this.http.put<void>(`${this.base}/etablissements/${id}/valider`, {});
  }

  rejeterEtablissement(id: number): Observable<void> {
    return this.http.put<void>(`${this.base}/etablissements/${id}/rejeter`, {});
  }

  desactiverUtilisateur(id: number): Observable<void> {
    return this.http.put<void>(`${this.base}/utilisateurs/${id}/desactiver`, {});
  }

  demandesUrgentes(): Observable<DemandeUrgente[]> {
    return this.http.get<DemandeUrgente[]>(`${this.base}/demandes-urgentes`);
  }

  diffuserAlerte(groupeSanguin: string, message: string): Observable<void> {
    return this.http.post<void>(`${this.base}/alertes`, { groupeSanguin, message });
  }
}
