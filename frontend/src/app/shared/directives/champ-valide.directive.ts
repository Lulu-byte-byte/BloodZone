import { Directive, ElementRef, inject } from '@angular/core';
import { NgControl } from '@angular/forms';
import { normaliserTelephone } from '../../core/outils';

/** Marque le champ invalide dès que la personne l'a quitté, sans attendre l'envoi du formulaire. */
@Directive({
  selector: '[bzChamp]',
  standalone: true,
  host: { '[attr.aria-invalid]': 'invalide', '(blur)': 'quitte()' }
})
export class ChampValideDirective {
  private controle = inject(NgControl);
  private element = inject<ElementRef<HTMLInputElement>>(ElementRef);

  get invalide(): 'true' | null {
    const c = this.controle.control;
    return c && c.invalid && c.touched ? 'true' : null;
  }

  /** Un téléphone valide est réécrit au format « +237 6 77 12 34 56 ». */
  quitte() {
    const c = this.controle.control;
    if (!c || this.element.nativeElement.type !== 'tel') return;
    const propre = normaliserTelephone(String(c.value ?? ''));
    if (propre) c.setValue(propre);
  }
}
