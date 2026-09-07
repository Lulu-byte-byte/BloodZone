import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ProfilResponse } from '../models/modeles';

@Injectable({ providedIn: 'root' })
export class ProfilService {
  constructor(private http: HttpClient) {}

  consulter(): Observable<ProfilResponse> {
    return this.http.get<ProfilResponse>(`${environment.apiUrl}/profil`);
  }

  mettreAJour(donnees: Partial<ProfilResponse>): Observable<ProfilResponse> {
    return this.http.put<ProfilResponse>(`${environment.apiUrl}/profil`, donnees);
  }
}
