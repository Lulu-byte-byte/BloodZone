import { Injectable, signal } from '@angular/core';

/** Suit les appels au serveur pour prévenir quand il met longtemps à répondre (réveil du serveur Render). */
@Injectable({ providedIn: 'root' })
export class EtatReseauService {
  static readonly DELAI_LENT_MS = 4000;

  private enCours = 0;
  private minuteur: ReturnType<typeof setTimeout> | null = null;
  readonly lent = signal(false);

  debut() {
    this.enCours++;
    if (this.enCours === 1) {
      this.minuteur = setTimeout(() => this.lent.set(true), EtatReseauService.DELAI_LENT_MS);
    }
  }

  fin() {
    this.enCours = Math.max(0, this.enCours - 1);
    if (this.enCours === 0) {
      if (this.minuteur) clearTimeout(this.minuteur);
      this.minuteur = null;
      this.lent.set(false);
    }
  }
}
