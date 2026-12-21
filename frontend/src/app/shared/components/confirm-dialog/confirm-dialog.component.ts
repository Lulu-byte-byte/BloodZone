import { TrPipe } from '../../../core/i18n/tr.pipe';
import { Component, ElementRef, effect, input, output, viewChild } from '@angular/core';

/** S'appuie sur <dialog> : le focus reste dans la boîte et Échap la ferme. */
@Component({
  selector: 'bz-confirm-dialog',
  standalone: true,
  imports: [TrPipe],
  template: `
    <dialog #boite (cancel)="$event.preventDefault(); annuler.emit()" aria-labelledby="titre-confirmation">
      <h2 id="titre-confirmation">{{ titre() | tr }}</h2>
      <p>{{ message() | tr }}</p>
      <div class="actions">
        <button type="button" class="btn btn--agir" (click)="confirmer.emit()">{{ texteConfirmer() | tr }}</button>
        <button type="button" class="btn" (click)="annuler.emit()">{{ texteAnnuler() | tr }}</button>
      </div>
    </dialog>
  `,
  styles: [`
    dialog { width: min(440px, calc(100vw - 32px)); border: 0; border-radius: 8px; padding: 24px; color: var(--marine); }
    dialog::backdrop { background: rgb(20 33 61 / .6); }
    p { margin: 10px 0 22px; }
  `]
})
export class ConfirmDialogComponent {
  titre = input('Confirmer');
  message = input('');
  texteConfirmer = input('Confirmer');
  texteAnnuler = input('Retour');
  ouvert = input(false);
  confirmer = output<void>();
  annuler = output<void>();

  private boite = viewChild.required<ElementRef<HTMLDialogElement>>('boite');

  constructor() {
    effect(() => {
      const dialogue = this.boite().nativeElement;
      if (this.ouvert() && !dialogue.open) dialogue.showModal();
      if (!this.ouvert() && dialogue.open) dialogue.close();
    });
  }
}
