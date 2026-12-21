import { DatePipe } from '@angular/common';
import { Component, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { DemandePublique } from '../../core/models/modeles';
import { messageErreur } from '../../core/outils';
import { AuthService } from '../../core/services/auth.service';
import { PublicService } from '../../core/services/public.service';
import { GouttesComponent } from '../../shared/components/gouttes/gouttes.component';
import { PartageComponent } from '../../shared/components/partage/partage.component';

@Component({
  selector: 'bz-demande-publique',
  standalone: true,
  imports: [DatePipe, RouterLink, GouttesComponent, PartageComponent],
  templateUrl: './demande-publique.component.html',
  changeDetection: ChangeDetectionStrategy.Eager,
  styleUrl: './demande-publique.component.scss'
})
export class DemandePubliqueComponent {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private auth = inject(AuthService);
  private publicService = inject(PublicService);

  /** Faux quand la personne arrive par le lien partagé : sert à mesurer l'effet du partage. */
  private depuisApp = this.route.snapshot.queryParamMap.has('app');

  demande = signal<DemandePublique | null>(null);
  erreur = signal<string | null>(null);

  constructor() {
    this.route.paramMap.pipe(takeUntilDestroyed()).subscribe((p) => {
      this.demande.set(null);
      this.erreur.set(null);
      this.publicService.demande(p.get('code') ?? '').subscribe({
        next: (d) => this.demande.set(d),
        error: (e) => this.erreur.set(messageErreur(e))
      });
    });
  }

  donner(d: DemandePublique) {
    const url = this.router.createUrlTree(['/donneur/rendez-vous'], { queryParams: { demande: d.code, ...(this.depuisApp ? {} : { partage: 1 }) } }).toString();
    if (this.auth.role() === 'DONNEUR') {
      this.router.navigateByUrl(url);
    } else {
      // Revient ici même après l'inscription et l'activation du compte
      this.auth.retenirRetour(url);
      this.router.navigateByUrl('/inscription');
    }
  }
}
