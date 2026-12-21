import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DemandePublique } from '../../core/models/modeles';
import { PublicService } from '../../core/services/public.service';
import { ListeDemandesComponent } from '../../shared/components/liste-demandes/liste-demandes.component';

@Component({
  selector: 'bz-demandes-publiques',
  standalone: true,
  imports: [RouterLink, ListeDemandesComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="large">
      <header class="entete-page">
        <h1>Demandes urgentes</h1>
        <p>Chaque demande a été ouverte par un hôpital vérifié. Le nom du patient n'apparaît jamais.</p>
      </header>
      <div class="section">
        <bz-liste-demandes [demandes]="demandes()" [charge]="charge()" />
      </div>
      <p class="section">Vous avez reçu un code ou un lien d'une famille ? <a routerLink="/">Saisissez-le sur l'accueil</a>.</p>
    </div>
  `
})
export class DemandesPubliquesComponent implements OnInit {
  private publicService = inject(PublicService);
  demandes = signal<DemandePublique[]>([]);
  charge = signal(false);

  ngOnInit() {
    this.publicService.demandesOuvertes().subscribe({
      next: (d) => { this.demandes.set(d); this.charge.set(true); },
      error: () => this.charge.set(true)
    });
  }
}
