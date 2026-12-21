import { DatePipe } from '@angular/common';
import { Pipe, PipeTransform, inject } from '@angular/core';
import { LangueService } from './langue.service';

/** {{ 'Voir la demande' | tr }}, ou avec paramètres : {{ '{n} donneurs manquent' | tr: { n: 3 } }} */
@Pipe({ name: 'tr', standalone: true, pure: false })
export class TrPipe implements PipeTransform {
  private langue = inject(LangueService);
  transform(texte: string | null | undefined, params?: Record<string, unknown>): string {
    return this.langue.t(texte, params);
  }
}

/** Comme le pipe date, dans la langue choisie. */
@Pipe({ name: 'dateL', standalone: true, pure: false })
export class DateLPipe implements PipeTransform {
  private langue = inject(LangueService);
  private dates = new DatePipe('fr');
  transform(valeur: string | number | Date | null | undefined, format = 'mediumDate'): string | null {
    const en = this.langue.langue() === 'en';
    // Les formats écrits pour le français (« 'à' H'h'mm ») ont leur équivalent anglais
    const f = en ? format.replace(/H'h'mm/g, 'h:mm a').replace(/H'h'/g, 'h a').replace(/'à'/g, "'at'") : format;
    return this.dates.transform(valeur, f, undefined, en ? 'en-US' : 'fr');
  }
}
