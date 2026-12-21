import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'bz-donner',
  standalone: true,
  imports: [RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="large">
      <header class="entete-page">
        <h1>Donner son sang</h1>
        <p>Un don prend environ une heure sur place, dont une dizaine de minutes de prélèvement. Voici comment ça se passe avec BloodZone.</p>
      </header>
      <div class="avec-cote">
        <div class="texte-long">
          <img class="photo-large" src="assets/photos/collecte.webp" srcset="assets/photos/collecte-800.webp 800w, assets/photos/collecte.webp 1600w" sizes="(max-width: 900px) 100vw, 1100px" width="1600" height="930" alt="Une médecin reçoit une jeune patiente dans son cabinet">
          <h2>Qui peut donner&nbsp;?</h2>
          <p>BloodZone applique les règles suivantes pour vous dire si vous pouvez prendre rendez-vous :</p>
          <ul>
            <li>avoir entre 18 et 60 ans ;</li>
            <li>attendre 90 jours après votre dernier don, même fait ailleurs ;</li>
            <li>être en bonne santé le jour du don.</li>
          </ul>
          <p>Sur place, l'équipe médicale vous pose quelques questions et décide si vous pouvez donner ce jour-là. Sa décision passe avant celle de l'application.</p>

          <h2>Les étapes</h2>
          <ol class="etapes-texte">
            <li><b>Créez votre compte</b> et indiquez votre groupe sanguin si vous le connaissez, votre ville et la date de votre dernier don.</li>
            <li><b>Choisissez une demande</b> qui correspond à votre groupe, ou un établissement proche de chez vous.</li>
            <li><b>Réservez un créneau.</b> Le nombre de places par heure est limité pour éviter l'attente.</li>
            <li><b>Venez donner</b> avec une pièce d'identité. L'établissement enregistre votre don.</li>
            <li><b>Suivez le résultat.</b> Votre poche est analysée avant d'entrer en stock, et vous êtes prévenu.</li>
          </ol>

          <h2>Après votre don</h2>
          <p>Votre tableau de bord indique la date à partir de laquelle vous pourrez donner à nouveau, et l'historique de vos dons.</p>
        </div>
        <aside class="cote">
          <div class="encart encart--marine">
            <h2>Prêt à aider&nbsp;?</h2>
            <p>Inscrivez-vous : vous serez prévenu quand un patient proche de chez vous a besoin de votre groupe.</p>
            <a class="btn btn--agir" [routerLink]="auth.estConnecte() ? auth.accueilEspace() : '/inscription'" style="margin-top: 16px">{{ auth.estConnecte() ? 'Mon espace' : 'Je deviens donneur' }}</a>
          </div>
          <div class="encart">
            <h2>À lire avant de venir</h2>
            <ul>
              <li><a routerLink="/conseils/le-jour-du-don">Le jour du don : comment bien se préparer</a></li>
              <li><a routerLink="/conseils/idees-recues">Les idées reçues</a></li>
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
