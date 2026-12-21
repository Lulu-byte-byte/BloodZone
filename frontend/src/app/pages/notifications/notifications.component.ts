import { TrPipe, DateLPipe } from '../../core/i18n/tr.pipe';
import { Component, OnInit, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { NotificationApp } from '../../core/models/modeles';
import { messageErreur } from '../../core/outils';
import { NotificationService } from '../../core/services/notification.service';

@Component({
  selector: 'bz-notifications',
  standalone: true,
  imports: [TrPipe, DateLPipe],
  templateUrl: './notifications.component.html',
  styleUrl: './notifications.component.scss'
})
export class NotificationsComponent implements OnInit {
  private service = inject(NotificationService);
  private router = inject(Router);
  liste = signal<NotificationApp[] | null>(null);
  erreur = signal<string | null>(null);

  ngOnInit() {
    this.service.lister().subscribe({
      next: (l) => {
        this.liste.set(l);
        if (l.some((n) => !n.lue)) this.service.toutMarquerLu().subscribe({ error: () => undefined });
      },
      error: (e) => this.erreur.set(messageErreur(e))
    });
  }

  ouvrir(evenement: Event, lien: string) {
    evenement.preventDefault();
    this.router.navigateByUrl(lien);
  }
}
