import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ProfilResponse } from '../models/modeles';

const COTE_ENVOI = 640;

@Injectable({ providedIn: 'root' })
export class ProfilService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/profil`;
  private versionPhoto: string | null = null;

  /** Adresse locale de la photo, partagée par l'en-tête et le profil. */
  readonly photo = signal<string | null>(null);

  consulter(): Observable<ProfilResponse> {
    return this.http.get<ProfilResponse>(this.base).pipe(tap((p) => this.chargerPhoto(p)));
  }

  mettreAJour(donnees: Partial<ProfilResponse>): Observable<ProfilResponse> {
    return this.http.put<ProfilResponse>(this.base, donnees);
  }

  async envoyerPhoto(fichier: File): Promise<Observable<ProfilResponse>> {
    const corps = new FormData();
    corps.append('photo', await this.reduire(fichier), 'photo.jpg');
    return this.http.put<ProfilResponse>(`${this.base}/photo`, corps).pipe(tap((p) => this.chargerPhoto(p)));
  }

  supprimerPhoto(): Observable<ProfilResponse> {
    return this.http.delete<ProfilResponse>(`${this.base}/photo`).pipe(tap((p) => this.chargerPhoto(p)));
  }

  supprimerCompte(motDePasse: string, confirmation: string): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(`${this.base}/suppression`, { motDePasse, confirmation });
  }

  oublier() {
    this.remplacer(null);
    this.versionPhoto = null;
  }

  private chargerPhoto(profil: ProfilResponse) {
    if (!profil.photoMiseAJour) return this.oublier();
    if (profil.photoMiseAJour === this.versionPhoto) return;
    this.http.get(`${this.base}/photo`, { responseType: 'blob' }).subscribe({
      next: (image) => {
        this.versionPhoto = profil.photoMiseAJour;
        this.remplacer(URL.createObjectURL(image));
      },
      error: () => undefined
    });
  }

  private remplacer(url: string | null) {
    const ancienne = this.photo();
    this.photo.set(url);
    if (ancienne) URL.revokeObjectURL(ancienne);
  }

  /** Recadre et allège avant l'envoi : une photo de téléphone passe de plusieurs Mo à quelques dizaines de Ko. */
  private async reduire(fichier: File): Promise<Blob> {
    const image = await createImageBitmap(fichier, { imageOrientation: 'from-image' });
    const cote = Math.min(image.width, image.height);
    const toile = document.createElement('canvas');
    toile.width = toile.height = Math.min(COTE_ENVOI, cote);
    const ctx = toile.getContext('2d')!;
    ctx.fillStyle = '#FFFFFF';
    ctx.fillRect(0, 0, toile.width, toile.height);
    ctx.drawImage(image, (image.width - cote) / 2, (image.height - cote) / 2, cote, cote, 0, 0, toile.width, toile.height);
    image.close();
    return new Promise((ok, ko) => toile.toBlob((b) => (b ? ok(b) : ko(new Error('image'))), 'image/jpeg', 0.85));
  }
}
