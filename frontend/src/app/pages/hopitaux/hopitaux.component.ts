import { TrPipe } from '../../core/i18n/tr.pipe';
import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { EtablissementPublic } from '../../core/models/modeles';
import { AuthService } from '../../core/services/auth.service';
import { PublicService } from '../../core/services/public.service';
import { EcgComponent } from '../../shared/components/ecg/ecg.component';
import { PhotoEtablissementComponent } from '../../shared/components/photo-etablissement/photo-etablissement.component';

/** L'annuaire des établissements vérifiés, avec la vraie photo de leur entrée. */
@Component({
  selector: 'bz-hopitaux',
  standalone: true,
  imports: [RouterLink, TrPipe, EcgComponent, PhotoEtablissementComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <section class="tete">
      <div class="large">
        <p class="surtitre-rouge">{{ 'Hôpitaux du réseau' | tr }}</p>
        <h1>{{ 'Là où votre sang devient un soin.' | tr }}</h1>
        <p class="chapeau">{{ "Chaque établissement a été vérifié par un coordinateur avant de pouvoir publier une demande. Repérez celui qui est près de chez vous, et l'entrée où vous présenter." | tr }}</p>
        @if (villes().length > 1 || avecDemande()) {
          <div class="filtres">
            <label for="ville" class="sr">{{ 'Ville' | tr }}</label>
            <select id="ville" (change)="ville.set($any($event.target).value)">
              <option value="">{{ 'Toutes les villes' | tr }}</option>
              @for (v of villes(); track v) { <option [value]="v">{{ v }}</option> }
            </select>
            <button type="button" class="bascule" [attr.aria-pressed]="avecDemande()" (click)="avecDemande.set(!avecDemande())">{{ 'Avec une demande en cours' | tr }}</button>
          </div>
        }
      </div>
      <bz-ecg [hauteur]="70" />
    </section>

    <section class="liste">
      <div class="large">
        @if (etablissements(); as liste) {
          @if (visibles().length) {
            <ul class="grille">
              @for (e of visibles(); track e.id) {
                <li><article>
                  <bz-photo-etablissement [id]="e.id" [version]="e.photoMiseAJour" [nom]="e.nom" ratio="4 / 3" />
                  <div class="corps">
                    <div class="etiquettes">
                      @if (e.demandesUrgentes) {
                        <span class="etiquette etiquette--rouge">{{ (e.demandesUrgentes > 1 ? '{n} demandes urgentes' : '1 demande urgente') | tr: { n: e.demandesUrgentes } }}</span>
                      } @else if (e.demandesOuvertes) {
                        <span class="etiquette etiquette--rouge-clair">{{ (e.demandesOuvertes > 1 ? '{n} demandes' : '1 demande') | tr: { n: e.demandesOuvertes } }}</span>
                      } @else {
                        <span class="etiquette">{{ 'Aucune demande en cours' | tr }}</span>
                      }
                      @if (e.autorisationVerifiee) {
                        <span class="verifie"><svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 3l7 3v6c0 4-3 7.5-7 9-4-1.5-7-5-7-9V6z"/><path d="M9 12l2 2 4-4"/></svg>{{ 'Autorisation vérifiée' | tr }}</span>
                      }
                    </div>
                    <h2>{{ e.nom }}</h2>
                    <p class="ou">{{ (e.type === 'BANQUE_DE_SANG' ? 'Banque de sang' : 'Hôpital') | tr }}{{ e.adresse ? ' · ' + e.adresse : '' }}{{ e.ville ? ', ' + e.ville : '' }}</p>
                    @if (e.repere) { <p class="detail">{{ e.repere }}</p> }
                    @if (e.horaires) { <p class="detail">{{ 'Reçoit les donneurs : {h}' | tr: { h: e.horaires } }}</p> }
                    <div class="actions-carte">
                      <a class="btn btn--marine" [routerLink]="auth.role() === 'DONNEUR' ? '/donneur/rendez-vous' : '/inscription'">{{ 'Prendre rendez-vous' | tr }}</a>
                      @if (e.telephone) { <a class="btn" [href]="'tel:' + e.telephone">{{ 'Appeler' | tr }}</a> }
                    </div>
                  </div>
                </article></li>
              }
            </ul>
          } @else {
            <p class="vide">{{ liste.length ? ('Aucun établissement ne correspond à ce choix.' | tr) : ("Aucun établissement n'a encore rejoint le réseau." | tr) }}</p>
          }
        } @else {
          <ul class="grille" aria-busy="true">
            <li class="sr" role="status">{{ 'Chargement…' | tr }}</li>
            @for (i of [1, 2, 3, 4]; track i) { <li aria-hidden="true"><span class="squelette" style="height: 360px; border-radius: 18px"></span></li> }
          </ul>
        }

        <div class="rejoindre">
          <div>
            <h2>{{ "Votre établissement n'est pas encore là ?" | tr }}</h2>
            <p>{{ "Inscrivez-le avec l'acte qui l'autorise à exercer. Un coordinateur le vérifie, puis vos demandes toucheront les donneurs de votre ville." | tr }}</p>
          </div>
          <a class="btn btn--blanc" routerLink="/inscription" [queryParams]="{ type: 'etablissement' }">{{ 'Inscrire mon établissement' | tr }}</a>
        </div>

        <div class="pourquoi">
          <h2>{{ 'Ce que BloodZone fait pour vous' | tr }}</h2>
          <dl>
            <div><dt>{{ 'Publier une demande' | tr }}</dt><dd>{{ 'Indiquez le groupe recherché, le nombre de donneurs et la date limite. BloodZone crée un lien public que la famille partage, et prévient les donneurs compatibles de votre ville qui peuvent donner.' | tr }}</dd></div>
            <div><dt>{{ 'Recevoir les donneurs' | tr }}</dt><dd>{{ 'Les donneurs choisissent un créneau parmi vos places libres. Vous confirmez, ils reçoivent un rappel. Un donneur qui ne vient pas libère sa place pour un autre.' | tr }}</dd></div>
            <div><dt>{{ 'Enregistrer les dons et le stock' | tr }}</dt><dd>{{ "Le don est enregistré à la fin du prélèvement. La poche entre en stock seulement quand vous saisissez un résultat d'analyse conforme." | tr }}</dd></div>
            <div><dt>{{ 'Mesurer votre activité' | tr }}</dt><dd>{{ 'Votre tableau de bord compte les dons du mois, les rendez-vous honorés et le délai avant le premier donneur, à partir de vos propres données.' | tr }}</dd></div>
          </dl>
        </div>
      </div>
    </section>
  `,
  styles: `
    .tete { padding-top: 56px; }
    .surtitre-rouge { font-size: 13px; font-weight: 700; letter-spacing: .08em; text-transform: uppercase; color: var(--rouge); }
    h1 { margin: 10px 0 14px; max-width: 760px; font-size: clamp(34px, 4.6vw, 52px); line-height: 1.04; letter-spacing: -.04em; font-weight: 800; }
    .chapeau { max-width: 620px; font-size: 18px; line-height: 1.55; color: var(--gris); }
    .filtres { display: flex; flex-wrap: wrap; gap: 10px; margin-top: 24px; }
    select { min-height: 44px; padding: 0 14px; border: 0; border-radius: 10px; background: var(--blanc); box-shadow: inset 0 0 0 1px rgb(20 33 61 / .2); font-size: 15px; }
    .bascule { min-height: 44px; padding: 0 16px; border: 0; border-radius: 10px; background: var(--blanc); box-shadow: inset 0 0 0 1px rgb(20 33 61 / .2); font-weight: 600; font-size: 14px; cursor: pointer; }
    .bascule[aria-pressed=true] { background: var(--fond-rouge); color: #A50D25; box-shadow: none; }
    bz-ecg { margin-top: 20px; }
    .liste { padding: 56px 0 90px; background: var(--fond); }
    .grille { display: grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr)); gap: 18px; }
    article { display: flex; flex-direction: column; height: 100%; border-radius: 18px; background: var(--blanc); overflow: hidden; box-shadow: 0 0 0 1px rgb(20 33 61 / .08), 0 10px 30px -22px rgb(20 33 61 / .4); }
    .corps { flex: 1; display: flex; flex-direction: column; gap: 8px; padding: 18px; }
    .etiquettes { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; }
    .etiquette { padding: 4px 9px; border-radius: 999px; background: var(--fond-2); font-size: 12px; font-weight: 600; }
    .etiquette--rouge { background: var(--rouge); color: var(--blanc); }
    .etiquette--rouge-clair { background: var(--fond-rouge); color: #A50D25; }
    h2 { font-size: 17px; font-weight: 700; }
    .ou { font-size: 14px; color: var(--gris); }
    .detail { font-size: 14px; line-height: 1.5; }
    .actions-carte { display: flex; flex-wrap: wrap; gap: 8px; margin-top: auto; padding-top: 8px; }
    .actions-carte .btn { min-height: 44px; border-radius: 10px; white-space: nowrap; }
    .actions-carte .btn--marine { flex: 1; }
    .vide { padding: 28px; border-radius: 18px; background: var(--blanc); color: var(--gris); }
    .rejoindre { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 20px; margin-top: 28px; padding: 26px 28px; border-radius: 20px; background: var(--marine); color: var(--blanc); }
    .rejoindre h2 { font-size: 22px; }
    .rejoindre p { margin-top: 4px; max-width: 64ch; color: #D5DBE7; }
    .btn--blanc { min-height: 48px; background: var(--blanc); color: var(--marine); box-shadow: none; }
    .pourquoi { margin-top: 56px; }
    .pourquoi h2 { font-size: 24px; letter-spacing: -.02em; }
    .pourquoi dl { display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 16px; margin-top: 18px; }
    .pourquoi dl > div { padding: 20px; border-radius: 16px; background: var(--blanc); box-shadow: var(--ombre); }
    .pourquoi dt { font-weight: 700; }
    .pourquoi dd { margin-top: 6px; font-size: 14px; line-height: 1.55; color: var(--gris); }
  `
})
export class HopitauxComponent implements OnInit {
  auth = inject(AuthService);
  private publicService = inject(PublicService);
  etablissements = signal<EtablissementPublic[] | null>(null);
  ville = signal('');
  avecDemande = signal(false);

  villes = computed(() => [...new Set((this.etablissements() ?? []).map((e) => e.ville?.trim()).filter((v): v is string => !!v))]
    .sort((a, b) => a.localeCompare(b, 'fr')));
  visibles = computed(() => (this.etablissements() ?? [])
    .filter((e) => !this.ville() || e.ville?.trim() === this.ville())
    .filter((e) => !this.avecDemande() || e.demandesOuvertes > 0));

  ngOnInit() {
    this.publicService.etablissements().subscribe({ next: (l) => this.etablissements.set(l), error: () => this.etablissements.set([]) });
  }
}
