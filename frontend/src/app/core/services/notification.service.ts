import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { NotificationApp } from '../models/modeles';

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/notifications`;

  readonly nonLues = signal(0);

  actualiser() {
    this.http.get<{ total: number }>(`${this.base}/non-lues`).subscribe({
      next: (r) => this.nonLues.set(r.total),
      error: () => undefined
    });
  }

  lister(): Observable<NotificationApp[]> {
    return this.http.get<NotificationApp[]>(this.base);
  }

  toutMarquerLu(): Observable<void> {
    return this.http.put<void>(`${this.base}/lues`, {}).pipe(tap(() => this.nonLues.set(0)));
  }
}
