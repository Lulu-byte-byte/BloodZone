import { TrPipe, DateLPipe } from '../../core/i18n/tr.pipe';
import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { DemandePublique } from '../../core/models/modeles';
import { echeance, messageErreur } from '../../core/outils';
import { LangueService } from '../../core/i18n/langue.service';
import { EcgComponent } from '../../shared/components/ecg/ecg.component';
import { PhotoEtablissementComponent } from '../../shared/components/photo-etablissement/photo-etablissement.component';
import { AuthService } from '../../core/services/auth.service';
import { PublicService } from '../../core/services/public.service';
import { GouttesComponent } from '../../shared/components/gouttes/gouttes.component';
import { PartageComponent } from '../../shared/components/partage/partage.component';

@Component({
  selector: 'bz-demande-publique',
  standalone: true,
  imports: [RouterLink, GouttesComponent, PartageComponent, TrPipe, DateLPipe, EcgComponent, PhotoEtablissementComponent],
  templateUrl: './demande-publique.component.html',
  styleUrl: './demande-publique.component.scss'
})
export class DemandePubliqueComponent {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private auth = inject(AuthService);
  private publicService = inject(PublicService);
  private l = inject(LangueService);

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

  quand(date: string) {
    return echeance(date, (x, p) => this.l.t(x, p), this.l.langue());
  }

  manque(n: number) {
    return n > 1 ? this.l.t('Il manque encore {n} donneurs', { n }) : this.l.t('Il manque encore 1 donneur');
  }

  /** « Il reste 6 h · jusqu'à 20 h », seulement dans les dernières 48 heures. */
  reste(date: string): string | null {
    const heures = Math.floor((new Date(date).getTime() - Date.now()) / 3_600_000);
    if (heures < 0 || heures >= 48) return null;
    const fin = new Date(date);
    const h = this.l.langue() === 'en'
      ? new Intl.DateTimeFormat('en-US', { hour: 'numeric', minute: fin.getMinutes() ? '2-digit' : undefined }).format(fin)
      : `${fin.getHours()} h${fin.getMinutes() ? String(fin.getMinutes()).padStart(2, '0') : ''}`;
    return heures < 1 ? this.l.t("Moins d'une heure · jusqu'à {h}", { h }) : this.l.t("Il reste {n} h · jusqu'à {h}", { n: heures, h });
  }

  itineraire(d: DemandePublique): string {
    const lieu = [d.nomEtablissement, d.adresseEtablissement, d.villeEtablissement, 'Cameroun'].filter(Boolean).join(', ');
    return `https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(lieu)}`;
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
