import { LangueService } from '../../../core/i18n/langue.service';
import { TrPipe } from '../../../core/i18n/tr.pipe';
import { ChangeDetectionStrategy, Component, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DemandePublique } from '../../../core/models/modeles';
import { echeance } from '../../../core/outils';
import { GouttesComponent } from '../gouttes/gouttes.component';
import { PhotoEtablissementComponent } from '../photo-etablissement/photo-etablissement.component';

/** Une carte par patient qui attend : la vraie photo de l'hôpital, le groupe, et combien de donneurs manquent. */
@Component({
  selector: 'bz-liste-demandes',
  standalone: true,
  imports: [RouterLink, TrPipe, GouttesComponent, PhotoEtablissementComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (demandes().length) {
      <ul class="cartes-demandes">
        @for (d of demandes(); track d.id) {
          <li>
            <article>
              <div class="haut">
                <bz-photo-etablissement [id]="d.etablissementId" [version]="d.photoEtablissement" [nom]="d.nomEtablissement" />
                <span class="groupe" [attr.aria-label]="('Groupe ' | tr) + d.groupeSanguinRecherche">{{ d.groupeSanguinRecherche }}</span>
                @if (d.niveauUrgence === 'ELEVEE') { <span class="urgent"><span class="pouls" aria-hidden="true"></span>{{ 'Urgent' | tr }}</span> }
              </div>
              <div class="corps">
                <div>
                  <h3>{{ d.nomEtablissement }}</h3>
                  <p class="ou">{{ d.villeEtablissement ? d.villeEtablissement + ' · ' : '' }}{{ quand(d.dateLimite) }}</p>
                </div>
                <bz-gouttes [total]="d.quantiteNecessaire" [recueillies]="d.pochesRecueillies" [attendus]="d.donneursAttendus" [taille]="22" [legende]="false" teinte="rouge" />
                <p class="manque">{{ manque(d.donneursManquants) }}</p>
                <a class="btn btn--marine" [routerLink]="['/d', d.code]">{{ 'Je peux aider' | tr }}</a>
              </div>
            </article>
          </li>
        }
      </ul>
    } @else if (charge()) {
      <p class="vide">{{ 'Aucune demande ouverte en ce moment. Inscrivez-vous comme donneur pour être prévenu de la prochaine.' | tr }}</p>
    } @else {
      <ul class="cartes-demandes" aria-busy="true">
        <li class="sr" role="status">{{ 'Chargement des demandes…' | tr }}</li>
        @for (i of [1, 2, 3]; track i) {
          <li aria-hidden="true"><article>
            <span class="squelette" style="display: block; aspect-ratio: 16 / 9; border-radius: 0"></span>
            <div class="corps"><span class="squelette" style="width: 60%; height: 16px"></span><span class="squelette" style="width: 40%; height: 12px"></span><span class="squelette" style="width: 100%; height: 46px; border-radius: 10px"></span></div>
          </article></li>
        }
      </ul>
    }
  `,
  styles: `
    .cartes-demandes { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 16px; }
    article { display: flex; flex-direction: column; height: 100%; border-radius: 18px; background: var(--blanc); overflow: hidden; box-shadow: 0 0 0 1px rgb(20 33 61 / .08), 0 10px 30px -20px rgb(20 33 61 / .4); }
    .haut { position: relative; }
    .groupe { position: absolute; left: 14px; bottom: -26px; display: grid; place-items: center; width: 58px; height: 58px; border-radius: 16px; background: var(--rouge); color: var(--blanc); font-weight: 800; font-size: 20px; box-shadow: 0 0 0 4px var(--blanc); }
    .urgent { position: absolute; right: 12px; top: 12px; display: inline-flex; align-items: center; gap: 7px; padding: 5px 10px; border-radius: 999px; background: var(--blanc); color: var(--rouge); font-size: 12px; font-weight: 700; letter-spacing: .04em; text-transform: uppercase; }
    .corps { flex: 1; display: flex; flex-direction: column; gap: 12px; padding: 36px 22px 22px; }
    h3 { font-size: 16px; font-weight: 700; }
    .ou { margin-top: 2px; font-size: 14px; color: var(--gris); }
    .manque { font-weight: 600; color: var(--rouge); }
    .btn { margin-top: auto; min-height: 46px; justify-content: center; }
    .vide { padding: 28px; border-radius: 18px; background: var(--fond); color: var(--gris); }
  `
})
export class ListeDemandesComponent {
  private l = inject(LangueService);
  demandes = input<DemandePublique[]>([]);
  /** Vrai une fois la réponse reçue, même vide. */
  charge = input(false);

  quand(date: string) {
    return echeance(date, (x, p) => this.l.t(x, p), this.l.langue());
  }

  manque(n: number) {
    if (!n) return this.l.t('plus personne ne manque');
    return n > 1 ? this.l.t('Il manque {n} donneurs', { n }) : this.l.t('Il manque 1 donneur');
  }
}
