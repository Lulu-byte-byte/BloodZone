import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { DemandeUrgente, RendezVous, StockSang, TableauDeBordEtablissement } from '../models/modeles';

@Injectable({ providedIn: 'root' })
export class EtablissementService {
  private base = `${environment.apiUrl}/etablissement`;
  constructor(private http: HttpClient) {}

  tableauDeBord(): Observable<TableauDeBordEtablissement> {
    return this.http.get<TableauDeBordEtablissement>(`${this.base}/tableau-de-bord`);
  }

  stock(): Observable<StockSang[]> {
    return this.http.get<StockSang[]>(`${this.base}/stock`);
  }

  mettreAJourStock(groupeSanguin: string, quantitePoches: number): Observable<StockSang> {
    const groupeEncode = encodeURIComponent(groupeSanguin);
    return this.http.put<StockSang>(`${this.base}/stock/${groupeEncode}`, { quantitePoches });
  }

  mesDemandes(): Observable<DemandeUrgente[]> {
    return this.http.get<DemandeUrgente[]>(`${this.base}/demandes-urgentes`);
  }

  publierDemande(payload: { groupeSanguinRecherche: string; quantiteNecessaire: number; niveauUrgence: string; description: string; dateLimite: string; }): Observable<DemandeUrgente> {
    return this.http.post<DemandeUrgente>(`${this.base}/demandes-urgentes`, payload);
  }

  cloturerDemande(id: number): Observable<void> {
    return this.http.put<void>(`${this.base}/demandes-urgentes/${id}/cloturer`, {});
  }

  rendezVous(): Observable<RendezVous[]> {
    return this.http.get<RendezVous[]>(`${this.base}/rendez-vous`);
  }

  confirmerRendezVous(id: number, statut: string): Observable<RendezVous> {
    return this.http.put<RendezVous>(`${this.base}/rendez-vous/${id}/confirmer`, { statut });
  }

  enregistrerDon(rendezVousId: number, quantiteMl: number): Observable<void> {
    return this.http.post<void>(`${this.base}/dons`, { rendezVousId, quantiteMl });
  }
}
