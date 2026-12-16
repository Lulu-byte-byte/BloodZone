import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Creneau, DemandeUrgente, Don, Etablissement, RendezVous, TableauDeBordDonneur } from '../models/modeles';

@Injectable({ providedIn: 'root' })
export class DonneurService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/donneur`;

  tableauDeBord(): Observable<TableauDeBordDonneur> {
    return this.http.get<TableauDeBordDonneur>(`${this.base}/tableau-de-bord`);
  }

  demandesUrgentes(): Observable<DemandeUrgente[]> {
    return this.http.get<DemandeUrgente[]>(`${this.base}/demandes-urgentes`);
  }

  etablissements(): Observable<Etablissement[]> {
    return this.http.get<Etablissement[]>(`${this.base}/etablissements`);
  }

  creneaux(etablissementId: number, date: string): Observable<Creneau[]> {
    return this.http.get<Creneau[]>(`${this.base}/etablissements/${etablissementId}/creneaux`, { params: { date } });
  }

  rendezVous(): Observable<RendezVous[]> {
    return this.http.get<RendezVous[]>(`${this.base}/rendez-vous`);
  }

  prendreRendezVous(demande: {
    profilEtablissementId: number; demandeUrgenteId: number | null; dateRendezVous: string; creneauHoraire: string; viaPartage: boolean;
  }): Observable<RendezVous> {
    return this.http.post<RendezVous>(`${this.base}/rendez-vous`, demande);
  }

  annulerRendezVous(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/rendez-vous/${id}`);
  }

  dons(): Observable<Don[]> {
    return this.http.get<Don[]>(`${this.base}/dons`);
  }
}
