import { Injectable, effect, inject, signal } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { RouterStateSnapshot, TitleStrategy } from '@angular/router';
import { LangueService } from './langue.service';

const TITRE_PAR_DEFAUT = 'BloodZone — Réseau de don de sang';

/** Le titre de l'onglet suit la page et la langue choisie. */
@Injectable({ providedIn: 'root' })
export class TitreTraduit extends TitleStrategy {
  private titre = inject(Title);
  private langue = inject(LangueService);
  private brut = signal(TITRE_PAR_DEFAUT);

  constructor() {
    super();
    effect(() => this.titre.setTitle(this.langue.t(this.brut())));
  }

  override updateTitle(etat: RouterStateSnapshot) {
    this.brut.set(this.buildTitle(etat) ?? TITRE_PAR_DEFAUT);
  }
}
