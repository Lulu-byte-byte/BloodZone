import { TrPipe } from '../../../core/i18n/tr.pipe';
import { Component, inject, signal } from '@angular/core';
import { GROUPES_SANGUINS } from '../../../core/models/modeles';
import { messageErreur } from '../../../core/outils';
import { LangueService } from '../../../core/i18n/langue.service';
import { CoordinateurService } from '../../../core/services/coordinateur.service';

@Component({
  selector: 'bz-coordinateur-alertes',
  standalone: true,
  imports: [TrPipe],
  templateUrl: './alertes.component.html',
  styleUrl: './alertes.component.scss'
})
export class AlertesComponent {
  private service = inject(CoordinateurService);
  groupes = GROUPES_SANGUINS;
  groupe = signal('TOUS');
  message = signal('');
  envoi = signal(false);
  succes = signal<string | null>(null);
  private l = inject(LangueService);
  erreur = signal<string | null>(null);

  envoyer(evenement: Event) {
    evenement.preventDefault();
    this.succes.set(null);
    if (!this.message().trim()) return this.erreur.set('Écrivez votre message.');
    this.erreur.set(null);
    this.envoi.set(true);
    this.service.diffuserAlerte(this.groupe(), this.message()).subscribe({
      next: (r) => {
        this.envoi.set(false);
        this.succes.set(!r.destinataires ? 'Aucun donneur actif dans ce groupe.'
          : this.l.t(r.destinataires > 1 ? 'Message envoyé à {n} donneurs.' : 'Message envoyé à {n} donneur.', { n: r.destinataires }));
        if (r.destinataires) this.message.set('');
      },
      error: (e) => { this.envoi.set(false); this.erreur.set(messageErreur(e)); }
    });
  }
}
