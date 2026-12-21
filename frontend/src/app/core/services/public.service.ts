import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ActivitePublique, DemandePublique, StatistiquesPubliques } from '../models/modeles';

@Injectable({ providedIn: 'root' })
export class PublicService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/public`;

  demande(code: string): Observable<DemandePublique> {
    return this.http.get<DemandePublique>(`${this.base}/demandes/${encodeURIComponent(code)}`);
  }

  demandesOuvertes(): Observable<DemandePublique[]> {
    return this.http.get<DemandePublique[]>(`${this.base}/demandes`);
  }

  contact(message: { nom: string; email: string; sujet: string; message: string; site: string }): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(`${this.base}/contact`, message);
  }

  activite(): Observable<ActivitePublique[]> {
    return this.http.get<ActivitePublique[]>(`${this.base}/activite`);
  }

  statistiques(): Observable<StatistiquesPubliques> {
    return this.http.get<StatistiquesPubliques>(`${this.base}/statistiques`);
  }
}
