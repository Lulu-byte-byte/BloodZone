import { TrPipe, DateLPipe } from '../../../core/i18n/tr.pipe';
import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { MessageContact } from '../../../core/models/modeles';
import { messageErreur } from '../../../core/outils';
import { CoordinateurService } from '../../../core/services/coordinateur.service';

@Component({
  selector: 'bz-coordinateur-messages',
  standalone: true,
  imports: [TrPipe, DateLPipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="page">
      <div class="intro">
        <h1>{{ 'Messages' | tr }}</h1>
        <p>{{ 'Les messages envoyés depuis la page Contact. Répondez par email, puis marquez-les comme traités.' | tr }}</p>
      </div>
      @if (erreur()) { <p class="message message--erreur" role="alert">{{ erreur() | tr }}</p> }
      @if (messages(); as liste) {
        @if (liste.length) {
          <p><b class="rouge">{{ aTraiter() }}</b> {{ 'à traiter sur' | tr }} {{ liste.length }}</p>
          <ul class="liste">
            @for (m of liste; track m.id) {
              <li [class.traite]="m.traite">
                <div class="tete-bloc">
                  <h2>{{ m.sujet | tr }}</h2>
                  <span class="petit">{{ m.dateEnvoi | dateL: 'd MMM y, HH:mm' }}</span>
                </div>
                <p class="petit">{{ m.nom }} · <a [href]="'mailto:' + m.email">{{ m.email }}</a></p>
                <p class="corps">{{ m.message }}</p>
                @if (m.traite) { <p class="bleu petit">{{ 'Traité' | tr }}</p> }
                @else { <button type="button" class="btn btn--mini" (click)="traiter(m)">{{ 'Marquer comme traité' | tr }}</button> }
              </li>
            }
          </ul>
        } @else {
          <p>{{ 'Aucun message pour le moment.' | tr }}</p>
        }
      } @else if (!erreur()) { <p role="status">{{ 'Chargement…' | tr }}</p> }
    </div>
  `,
  styles: `.corps { margin: 10px 0 14px; white-space: pre-line; max-width: 70ch; } .traite { opacity: .7; } h2 { font-size: 19px; }`
})
export class MessagesComponent {
  private service = inject(CoordinateurService);
  messages = signal<MessageContact[] | null>(null);
  erreur = signal<string | null>(null);
  aTraiter = computed(() => (this.messages() ?? []).filter((m) => !m.traite).length);

  constructor() {
    this.service.messages().subscribe({ next: (l) => this.messages.set(l), error: (e) => this.erreur.set(messageErreur(e)) });
  }

  traiter(message: MessageContact) {
    this.service.messageTraite(message.id).subscribe({
      next: () => this.messages.update((l) => (l ?? []).map((m) => (m.id === message.id ? { ...m, traite: true } : m))),
      error: (e) => this.erreur.set(messageErreur(e))
    });
  }
}
