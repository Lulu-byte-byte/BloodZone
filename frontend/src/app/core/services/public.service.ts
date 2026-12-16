import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { DemandePublique, StatistiquesPubliques } from '../models/modeles';

@Injectable({ providedIn: 'root' })
export class PublicService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/public`;

  demande(code: string): Observable<DemandePublique> {
    return this.http.get<DemandePublique>(`${this.base}/demandes/${encodeURIComponent(code)}`);
  }

  statistiques(): Observable<StatistiquesPubliques> {
    return this.http.get<StatistiquesPubliques>(`${this.base}/statistiques`);
  }
}
