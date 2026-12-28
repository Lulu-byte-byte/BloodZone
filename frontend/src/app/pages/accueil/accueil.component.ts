import { LangueService } from '../../core/i18n/langue.service';
import { TrPipe } from '../../core/i18n/tr.pipe';

import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { ActivitePublique, DemandePublique, GROUPES_SANGUINS, StatistiquesPubliques } from '../../core/models/modeles';
import { duree, echeance, ilYA } from '../../core/outils';
import { AuthService } from '../../core/services/auth.service';
import { PublicService } from '../../core/services/public.service';
import { ListeDemandesComponent } from '../../shared/components/liste-demandes/liste-demandes.component';
import { EcgComponent } from '../../shared/components/ecg/ecg.component';
import { GouttesComponent } from '../../shared/components/gouttes/gouttes.component';
import { IllustrationComponent } from '../../shared/components/illustration/illustration.component';

/** Le receveur doit posséder chaque antigène du donneur (A, B et rhésus). */
function peutDonner(donneur: string, receveur: string): boolean {
  return ['A', 'B', '+'].every((antigene) => !donneur.includes(antigene) || receveur.includes(antigene));
}

@Component({
  selector: 'bz-accueil',
  standalone: true,
  imports: [RouterLink, ListeDemandesComponent, TrPipe, EcgComponent, GouttesComponent, IllustrationComponent],
  templateUrl: './accueil.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  styleUrl: './accueil.component.scss'
})
export class AccueilComponent implements OnInit {
  auth = inject(AuthService);
  private l = inject(LangueService);
  private router = inject(Router);
  private publicService = inject(PublicService);

  groupes = GROUPES_SANGUINS;
  groupe = signal('O+');
  stats = signal<StatistiquesPubliques | null>(null);
  demandes = signal<DemandePublique[]>([]);
  charge = signal(false);
  activite = signal<ActivitePublique[]>([]);

  /** La demande montrée dans le visuel : la plus urgente, sinon la plus proche de sa date limite. */
  enTete = computed(() => this.demandes().find((d) => d.niveauUrgence === 'ELEVEE') ?? this.demandes()[0] ?? null);
  reservation = computed(() => this.activite().find((a) => a.type === 'RESERVATION') ?? null);
  complete = computed(() => this.activite().find((a) => a.type === 'DEMANDE_COMPLETE') ?? null);

  /** Seulement les chiffres réels non nuls ; rien sous deux chiffres, pour ne pas afficher un réseau vide. */
  chiffres = computed(() => {
    const s = this.stats();
    if (!s) return [];
    const t = (x: string, p?: Record<string, unknown>) => this.l.t(x, p);
    const n = (x: number) => new Intl.NumberFormat(this.l.langue() === 'en' ? 'en-US' : 'fr-FR').format(x);
    const c: { valeur: string; libelle: string; note?: string }[] = [];
    if (s.pochesRecueillies) c.push({ valeur: n(s.pochesRecueillies), libelle: t(s.pochesRecueillies > 1 ? 'poches de sang recueillies' : 'poche de sang recueillie'), note: s.pochesCeMois ? t('dont {n} ce mois-ci', { n: n(s.pochesCeMois) }) : undefined });
    if (s.demandesCompletees) c.push({ valeur: n(s.demandesCompletees), libelle: t(s.demandesCompletees > 1 ? 'patients qui ont trouvé tous leurs donneurs' : 'patient qui a trouvé tous ses donneurs') });
    if (s.delaiMedianHeures !== null && s.delaiMedianHeures !== undefined) c.push({ valeur: duree(Math.max(1, s.delaiMedianHeures) * 60, t), libelle: t('pour trouver tous les donneurs'), note: t('délai médian d\'une demande') });
    if (s.donneurs) c.push({ valeur: n(s.donneurs), libelle: t(s.donneurs > 1 ? 'donneurs inscrits' : 'donneur inscrit') });
    if (s.venusParPartage) c.push({ valeur: n(s.venusParPartage), libelle: t(s.venusParPartage > 1 ? 'venus grâce à un lien partagé' : 'venu grâce à un lien partagé'), note: t('WhatsApp, SMS, bouche-à-oreille') });
    if (s.etablissements) c.push({ valeur: n(s.etablissements), libelle: t(s.etablissements > 1 ? 'établissements vérifiés' : 'établissement vérifié'), note: s.villes > 1 ? t('dans {n} villes', { n: s.villes }) : undefined });
    return c.length >= 2 ? c.slice(0, 4) : [];
  });

  donneA = computed(() => GROUPES_SANGUINS.filter((g) => peutDonner(this.groupe(), g)));
  recoitDe = computed(() => GROUPES_SANGUINS.filter((g) => peutDonner(g, this.groupe())));

  ngOnInit() {
    this.publicService.activite().subscribe({ next: (a) => this.activite.set(a), error: () => undefined });
    this.publicService.statistiques().subscribe({ next: (s) => this.stats.set(s), error: () => undefined });
    this.publicService.demandesOuvertes().subscribe({
      next: (d) => { this.demandes.set(d); this.charge.set(true); },
      error: () => this.charge.set(true)
    });
  }

  phrase(a: ActivitePublique): string {
    const g = a.groupeSanguin ?? '';
    switch (a.type) {
      case 'RESERVATION': return g ? this.l.t('Un donneur {g} a réservé un créneau', { g }) : this.l.t('Un donneur a réservé un créneau');
      case 'DEMANDE_OUVERTE': return this.l.t('Nouvelle demande {g}', { g }).trim();
      default: return this.l.t('Demande {g} complète : tous les donneurs sont trouvés', { g });
    }
  }

  ilYA(date: string) {
    return ilYA(date, (x, p) => this.l.t(x, p));
  }

  quand(date: string) {
    return echeance(date, (x, p) => this.l.t(x, p), this.l.langue());
  }

  manque(n: number) {
    if (!n) return this.l.t('plus personne ne manque');
    return n > 1 ? this.l.t('Il manque {n} donneurs', { n }) : this.l.t('Il manque 1 donneur');
  }

  ouvrir(evenement: Event, saisie: string) {
    evenement.preventDefault();
    // Accepte le code seul ou le lien entier collé
    const code = saisie.trim().split('/').pop()?.toUpperCase();
    if (code) this.router.navigate(['/d', code]);
  }
}
