import { DOCUMENT } from '@angular/common';
import { Injectable, inject, signal } from '@angular/core';

export type Langue = 'fr' | 'en';
const CLE = 'bloodzone_langue';

/**
 * Le français est la langue source : chaque texte de l'application est sa propre clé.
 * La traduction anglaise est chargée à la demande depuis assets/i18n/en.json ;
 * un texte absent du fichier reste en français.
 */
@Injectable({ providedIn: 'root' })
export class LangueService {
  private document = inject(DOCUMENT);
  readonly langue = signal<Langue>('fr');
  private readonly dictionnaire = signal<Record<string, string>>({});

  constructor() {
    let choix: string | null = null;
    try { choix = localStorage.getItem(CLE); } catch { /* stockage indisponible */ }
    const navigateur = typeof navigator !== 'undefined' && navigator.language?.toLowerCase().startsWith('en');
    this.choisir(choix === 'en' || (!choix && navigateur) ? 'en' : 'fr', false);
  }

  async choisir(langue: Langue, memoriser = true) {
    if (memoriser) { try { localStorage.setItem(CLE, langue); } catch { /* stockage indisponible */ } }
    if (langue === 'en' && !Object.keys(this.dictionnaire()).length) {
      try {
        const r = await fetch('assets/i18n/en.json');
        if (r.ok) this.dictionnaire.set(await r.json());
      } catch { /* hors ligne : on reste lisible en français */ }
    }
    this.langue.set(langue);
    this.document.documentElement.lang = langue;
  }

  /** Traduit un texte français ; {nom} est remplacé par la valeur du paramètre du même nom. */
  t(texte: string | null | undefined, params?: Record<string, unknown>): string {
    if (texte === null || texte === undefined) return '';
    let r = this.langue() === 'en' ? (this.dictionnaire()[texte] ?? texte) : texte;
    if (params) for (const [k, v] of Object.entries(params)) r = r.split(`{${k}}`).join(String(v ?? ''));
    return r;
  }
}
