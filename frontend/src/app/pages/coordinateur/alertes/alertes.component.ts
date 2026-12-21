import { Component, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { GROUPES_SANGUINS } from '../../../core/models/modeles';
import { messageErreur, pluriel } from '../../../core/outils';
import { CoordinateurService } from '../../../core/services/coordinateur.service';

@Component({
  selector: 'bz-coordinateur-alertes',
  standalone: true,
  imports: [],
  templateUrl: './alertes.component.html',
  changeDetection: ChangeDetectionStrategy.Eager,
  styleUrl: './alertes.component.scss'
})
export class AlertesComponent {
  private service = inject(CoordinateurService);
  groupes = GROUPES_SANGUINS;
  groupe = signal('TOUS');
  message = signal('');
  envoi = signal(false);
  succes = signal<string | null>(null);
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
        this.succes.set(r.destinataires ? `Message envoyé à ${pluriel(r.destinataires, 'donneur')}.` : 'Aucun donneur actif dans ce groupe.');
        if (r.destinataires) this.message.set('');
      },
      error: (e) => { this.envoi.set(false); this.erreur.set(messageErreur(e)); }
    });
  }
}
