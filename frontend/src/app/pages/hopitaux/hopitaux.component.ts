import { TrPipe } from '../../core/i18n/tr.pipe';
import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'bz-hopitaux',
  standalone: true,
  imports: [RouterLink, TrPipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="large">
      <header class="entete-page">
        <h1>{{ 'Pour les hôpitaux et banques de sang' | tr }}</h1>
        <p>{{ "BloodZone vous aide à trouver les donneurs qui manquent, à les recevoir à l'heure et à suivre votre stock." | tr }}</p>
      </header>
      <div class="avec-cote">
        <div class="texte-long">
          <img class="photo-large" src="assets/photos/soignants.webp" width="900" height="1000" [alt]="'Deux soignants en tenue verte marchent dans une rue animée' | tr">
          <h2>{{ 'Publier une demande' | tr }}</h2>
          <p>{{ 'Indiquez le groupe recherché, le nombre de donneurs et la date limite. BloodZone crée un lien public que la famille partage, et prévient les donneurs compatibles de votre ville qui peuvent donner.' | tr }}</p>
          <h2>{{ 'Recevoir les donneurs' | tr }}</h2>
          <p>{{ 'Les donneurs choisissent un créneau parmi vos places libres. Vous confirmez, ils reçoivent un rappel. Un donneur qui ne vient pas libère sa place pour un autre.' | tr }}</p>
          <h2>{{ 'Enregistrer les dons et le stock' | tr }}</h2>
          <p>{{ "Le don est enregistré à la fin du prélèvement. La poche entre en stock seulement quand vous saisissez un résultat d'analyse conforme." | tr }}</p>
          <h2>{{ 'Mesurer votre activité' | tr }}</h2>
          <p>{{ 'Votre tableau de bord compte les dons du mois, les rendez-vous honorés et le délai avant le premier donneur, à partir de vos propres données.' | tr }}</p>
          <h2>{{ 'Comment rejoindre le réseau' | tr }}</h2>
          <p>{{ "Inscrivez votre établissement. Un coordinateur vérifie votre demande avant d'ouvrir le compte : c'est ce qui garantit aux familles que chaque demande est réelle." | tr }}</p>
        </div>
        <aside class="cote">
          <div class="encart encart--marine">
            <h2>{{ 'Inscrire mon établissement' | tr }}</h2>
            <p>{{ 'Gratuit. Le compte est ouvert après vérification par un coordinateur.' | tr }}</p>
            <a class="btn btn--agir" routerLink="/inscription" [queryParams]="{ type: 'etablissement' }" style="margin-top: 16px">{{ 'Commencer' | tr }}</a>
          </div>
          <div class="encart">
            <h2>{{ 'Une question ?' | tr }}</h2>
            <p>{{ 'Écrivez-nous depuis la' | tr }} <a routerLink="/contact">{{ 'page Contact' | tr }}</a>.</p>
          </div>
        </aside>
      </div>
    </div>
  `
})
export class HopitauxComponent {}
