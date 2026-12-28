import { TrPipe } from '../../core/i18n/tr.pipe';
import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { IllustrationComponent } from '../../shared/components/illustration/illustration.component';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'bz-donner',
  standalone: true,
  imports: [RouterLink, TrPipe, IllustrationComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="large">
      <header class="entete-page">
        <h1>{{ 'Donner son sang' | tr }}</h1>
        <p>{{ 'Un don prend environ une heure sur place, dont une dizaine de minutes de prélèvement. Voici comment ça se passe avec BloodZone.' | tr }}</p>
      </header>
      <div class="avec-cote">
        <div class="texte-long">
          <ol class="parcours-don" [attr.aria-label]="'Ce que devient votre don' | tr">
            <li class="rose"><bz-illustration nom="poche" /><b>{{ 'Vous donnez 450 mL' | tr }}</b></li>
            <li class="bleu-clair"><bz-illustration nom="separation" /><b>{{ 'Le laboratoire sépare' | tr }}</b></li>
            <li class="gris-clair"><bz-illustration nom="transfusion" /><b>{{ "Jusqu'à trois patients" | tr }}</b></li>
          </ol>
          <h2>{{ 'Qui peut donner ?' | tr }}</h2>
          <p>{{ 'BloodZone applique les règles suivantes pour vous dire si vous pouvez prendre rendez-vous :' | tr }}</p>
          <ul>
            <li>{{ 'avoir entre 18 et 60 ans ;' | tr }}</li>
            <li>{{ 'attendre 90 jours après votre dernier don, même fait ailleurs ;' | tr }}</li>
            <li>{{ 'être en bonne santé le jour du don.' | tr }}</li>
          </ul>
          <p>{{ "Sur place, l'équipe médicale vous pose quelques questions et décide si vous pouvez donner ce jour-là. Sa décision passe avant celle de l'application." | tr }}</p>

          <h2>{{ 'Les étapes' | tr }}</h2>
          <ol class="etapes-texte">
            <li><b>{{ 'Créez votre compte' | tr }}</b> {{ 'et indiquez votre groupe sanguin si vous le connaissez, votre ville et la date de votre dernier don.' | tr }}</li>
            <li><b>{{ 'Choisissez une demande' | tr }}</b> {{ 'qui correspond à votre groupe, ou un établissement proche de chez vous.' | tr }}</li>
            <li><b>{{ 'Réservez un créneau.' | tr }}</b> {{ "Le nombre de places par heure est limité pour éviter l'attente." | tr }}</li>
            <li><b>{{ 'Venez donner' | tr }}</b> {{ "avec une pièce d'identité. L'établissement enregistre votre don." | tr }}</li>
            <li><b>{{ 'Suivez le résultat.' | tr }}</b> {{ "Votre poche est analysée avant d'entrer en stock, et vous êtes prévenu." | tr }}</li>
          </ol>

          <h2>{{ 'Après votre don' | tr }}</h2>
          <p>{{ "Votre tableau de bord indique la date à partir de laquelle vous pourrez donner à nouveau, et l'historique de vos dons." | tr }}</p>
        </div>
        <aside class="cote">
          <div class="encart encart--marine">
            <h2>{{ 'Prêt à aider ?' | tr }}</h2>
            <p>{{ 'Inscrivez-vous : vous serez prévenu quand un patient proche de chez vous a besoin de votre groupe.' | tr }}</p>
            <a class="btn btn--agir" [routerLink]="auth.estConnecte() ? auth.accueilEspace() : '/inscription'" style="margin-top: 16px">{{ auth.estConnecte() ? ('Mon espace' | tr) : ('Je deviens donneur' | tr) }}</a>
          </div>
          <div class="encart">
            <h2>{{ 'À lire avant de venir' | tr }}</h2>
            <ul>
              <li><a routerLink="/conseils/le-jour-du-don">{{ 'Le jour du don : comment bien se préparer' | tr }}</a></li>
              <li><a routerLink="/conseils/idees-recues">{{ 'Les idées reçues' | tr }}</a></li>
            </ul>
          </div>
        </aside>
      </div>
    </div>
  `,
  styles: `.etapes-texte { list-style: decimal; padding-left: 22px; margin-top: 14px; line-height: 1.65; } .etapes-texte li + li { margin-top: 8px; }`
})
export class DonnerComponent {
  auth = inject(AuthService);
}
