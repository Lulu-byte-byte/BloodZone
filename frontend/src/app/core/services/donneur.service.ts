import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { DemandeUrgente, Don, RendezVous, TableauDeBordDonneur } from '../models/modeles';

@Injectable({ providedIn: 'root' })
export class DonneurService {
  private base = `${environment.apiUrl}/donneur`;
  constructor(private http: HttpClient) {}

  tableauDeBord(): Observable<TableauDeBordDonneur> {
    return this.http.get<TableauDeBordDonneur>(`${this.base}/tableau-de-bord`);
  }

  demandesUrgentes(): Observable<DemandeUrgente[]> {
    return this.http.get<DemandeUrgente[]>(`${this.base}/demandes-urgentes`);
  }

  prendreRendezVous(payload: { profilEtablissementId: number; demandeUrgenteId?: number; dateRendezVous: string; creneauHoraire: string; }): Observable<RendezVous> {
    return this.http.post<RendezVous>(`${this.base}/rendez-vous`, payload);
  }

  annulerRendezVous(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/rendez-vous/${id}`);
  }

  historiqueDons(): Observable<Don[]> {
    return this.http.get<Don[]>(`${this.base}/dons`);
  }
}
